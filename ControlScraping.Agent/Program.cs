using System.Collections.Concurrent;
using System.Diagnostics;
using System.Text;
using ControlScraping.Shared;
using Microsoft.Extensions.Options;

var builder = WebApplication.CreateBuilder(args);

builder.Host.UseWindowsService();

builder.Services.Configure<AgentOptions>(builder.Configuration.GetSection("Agent"));
builder.Services.AddSingleton<ActionStore>();
builder.Services.AddSingleton<AgentActionRunner>();
builder.Services.AddEndpointsApiExplorer();

var app = builder.Build();

var agentOptions = app.Services.GetRequiredService<IOptions<AgentOptions>>().Value;

app.Use(async (ctx, next) =>
{
    if (ctx.Request.Path.StartsWithSegments("/ping"))
    {
        await next();
        return;
    }

    string? apiKey = ctx.Request.Headers["X-API-KEY"];
    if (string.IsNullOrWhiteSpace(agentOptions.ApiKey) || apiKey != agentOptions.ApiKey)
    {
        ctx.Response.StatusCode = StatusCodes.Status401Unauthorized;
        await ctx.Response.WriteAsync("Unauthorized");
        return;
    }

    await next();
});

app.MapGet("/ping", () => Results.Ok("pong"));

app.MapPost("/run", (ActionRequest request, ActionStore store, AgentActionRunner runner, IOptions<AgentOptions> opts, HttpContext context) =>
{
    var allowed = opts.Value.AllowedActions;
    if (allowed is { Count: > 0 } && !allowed.Any(a => a.Equals(request.ActionCode, StringComparison.OrdinalIgnoreCase)))
    {
        return Results.BadRequest($"Action not allowed: {request.ActionCode}");
    }

    string id = Guid.NewGuid().ToString("N");
    var pending = new ActionStatus(id, ActionState.Pending, DateTimeOffset.UtcNow, null, null, null, null);
    store.Set(pending);

    _ = runner.RunAsync(id, request, store, context.RequestAborted);

    return Results.Ok(new ActionResponse(id));
});

app.MapGet("/status/{id}", (string id, ActionStore store) =>
{
    return store.TryGet(id, out var status) ? Results.Ok(status) : Results.NotFound();
});

app.MapGet("/download", (string file, IOptions<AgentOptions> opts) =>
{
    string root = opts.Value.ResolveDownloadPath();
    string fullPath = Path.GetFullPath(Path.Combine(root, file));
    string rootFull = Path.GetFullPath(root);
    if (!fullPath.StartsWith(rootFull, StringComparison.OrdinalIgnoreCase))
    {
        return Results.BadRequest("Invalid path");
    }
    if (!System.IO.File.Exists(fullPath))
    {
        return Results.NotFound();
    }
    return Results.File(fullPath, "application/octet-stream", Path.GetFileName(fullPath));
});

app.Run();

internal sealed class AgentOptions
{
    public string ApiKey { get; set; } = "changeme";
    public string DownloadsPath { get; set; } = "Downloads";
    public List<string> AllowedActions { get; set; } = new();

    public string ResolveDownloadPath() => Path.GetFullPath(DownloadsPath);
}

internal sealed class ActionStore
{
    private readonly ConcurrentDictionary<string, ActionStatus> _storage = new();

    public void Set(ActionStatus status) => _storage[status.ActionId] = status;

    public bool TryGet(string id, out ActionStatus? status) => _storage.TryGetValue(id, out status);
}

internal sealed class AgentActionRunner
{
    private readonly AgentOptions _options;

    public AgentActionRunner(IOptions<AgentOptions> options)
    {
        _options = options.Value;
        Directory.CreateDirectory(_options.ResolveDownloadPath());
    }

    public async Task RunAsync(string id, ActionRequest request, ActionStore store, CancellationToken cancellationToken)
    {
        var started = DateTimeOffset.UtcNow;
        store.Set(new ActionStatus(id, ActionState.Running, started, null, null, null, null));

        using var cts = CancellationTokenSource.CreateLinkedTokenSource(cancellationToken);
        if (request.TimeoutSeconds > 0)
        {
            cts.CancelAfter(TimeSpan.FromSeconds(request.TimeoutSeconds));
        }

        try
        {
            ActionResult result = request.ActionCode switch
            {
                var code when code.Equals(ActionCodes.RunProcess, StringComparison.OrdinalIgnoreCase)
                    => await RunProcessAsync(request, cts.Token),
                _ => ActionResult.NotImplemented(request.ActionCode)
            };

            var finished = DateTimeOffset.UtcNow;
            store.Set(new ActionStatus(id, result.State, started, finished, result.Stdout, result.Stderr, result.Error));
        }
        catch (OperationCanceledException)
        {
            store.Set(new ActionStatus(id, ActionState.Timeout, started, DateTimeOffset.UtcNow, null, null, "Timeout"));
        }
        catch (Exception ex)
        {
            store.Set(new ActionStatus(id, ActionState.Fail, started, DateTimeOffset.UtcNow, null, null, ex.Message));
        }
    }

    private async Task<ActionResult> RunProcessAsync(ActionRequest request, CancellationToken token)
    {
        string? file = request.Args?.GetValueOrDefault("file");
        if (string.IsNullOrWhiteSpace(file))
        {
            return ActionResult.Fail("Missing arg 'file'");
        }

        string arguments = request.Args?.GetValueOrDefault("arguments") ?? string.Empty;
        string? workingDir = request.Args?.GetValueOrDefault("workingDirectory");
        string workDir = string.IsNullOrWhiteSpace(workingDir) ? Environment.CurrentDirectory : workingDir!;

        var psi = new ProcessStartInfo
        {
            FileName = file,
            Arguments = arguments,
            WorkingDirectory = workDir,
            RedirectStandardOutput = true,
            RedirectStandardError = true,
            UseShellExecute = false,
            CreateNoWindow = true
        };

        using var process = new Process { StartInfo = psi, EnableRaisingEvents = true };

        var stdout = new StringBuilder();
        var stderr = new StringBuilder();

        process.OutputDataReceived += (_, e) =>
        {
            if (e.Data is { })
            {
                stdout.AppendLine(e.Data);
            }
        };
        process.ErrorDataReceived += (_, e) =>
        {
            if (e.Data is { })
            {
                stderr.AppendLine(e.Data);
            }
        };

        if (!process.Start())
        {
            return ActionResult.Fail("Process did not start");
        }

        process.BeginOutputReadLine();
        process.BeginErrorReadLine();

        await process.WaitForExitAsync(token);

        var state = process.ExitCode == 0 ? ActionState.Success : ActionState.Fail;
        string? error = process.ExitCode == 0 ? null : $"Exit code {process.ExitCode}";

        return new ActionResult(state, stdout.ToString(), stderr.ToString(), error);
    }
}

internal record ActionResult(ActionState State, string? Stdout, string? Stderr, string? Error)
{
    public static ActionResult Fail(string error) => new(ActionState.Fail, null, null, error);
    public static ActionResult NotImplemented(string code) => new(ActionState.Fail, null, null, $"Action {code} not implemented");
}
