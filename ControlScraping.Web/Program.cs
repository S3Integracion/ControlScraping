using System.Diagnostics;
using System.Net.Http.Json;
using ControlScraping.Shared;
using Microsoft.Extensions.Options;

var builder = WebApplication.CreateBuilder(args);

builder.Services.Configure<ControllerOptions>(builder.Configuration.GetSection("Controller"));
builder.Services.AddSingleton<NodeRegistry>();
builder.Services.AddHttpClient();
builder.Services.AddEndpointsApiExplorer();

var app = builder.Build();

app.UseHttpsRedirection();

app.MapGet("/nodes", (NodeRegistry registry) => Results.Ok(registry.Nodes));

app.MapGet("/nodes/{alias}/ping", async (string alias, NodeRegistry registry, IHttpClientFactory httpClientFactory) =>
{
    if (!registry.TryGet(alias, out var node))
    {
        return Results.NotFound();
    }

    var client = httpClientFactory.CreateClient();
    client.Timeout = TimeSpan.FromSeconds(3);
    client.DefaultRequestHeaders.Add("X-API-KEY", node.ApiKey);

    var sw = Stopwatch.StartNew();
    try
    {
        var response = await client.GetAsync($"http://{node.Ip}:{node.Port}/ping");
        sw.Stop();
        string body = await response.Content.ReadAsStringAsync();
        bool ok = response.IsSuccessStatusCode;
        long rtt = ok ? sw.ElapsedMilliseconds : -1;
        return Results.Ok(new NodePingResult(node.Alias, ok, rtt, ok ? body : response.StatusCode.ToString()));
    }
    catch (Exception ex)
    {
        sw.Stop();
        return Results.Ok(new NodePingResult(node.Alias, false, -1, ex.Message));
    }
});

app.MapPost("/nodes/{alias}/run", async (string alias, ActionRequest request, NodeRegistry registry, IHttpClientFactory httpClientFactory) =>
{
    if (!registry.TryGet(alias, out var node))
    {
        return Results.NotFound();
    }

    var client = httpClientFactory.CreateClient();
    client.DefaultRequestHeaders.Add("X-API-KEY", node.ApiKey);
    try
    {
        var response = await client.PostAsJsonAsync($"http://{node.Ip}:{node.Port}/run", request);
        if (!response.IsSuccessStatusCode)
        {
            string errorBody = await response.Content.ReadAsStringAsync();
            return Results.Text(errorBody, statusCode: (int)response.StatusCode);
        }
        var actionResponse = await response.Content.ReadFromJsonAsync<ActionResponse>();
        return Results.Ok(actionResponse);
    }
    catch (Exception ex)
    {
        return Results.BadRequest(ex.Message);
    }
});

app.MapGet("/nodes/{alias}/status/{id}", async (string alias, string id, NodeRegistry registry, IHttpClientFactory httpClientFactory) =>
{
    if (!registry.TryGet(alias, out var node))
    {
        return Results.NotFound();
    }

    var client = httpClientFactory.CreateClient();
    client.DefaultRequestHeaders.Add("X-API-KEY", node.ApiKey);
    try
    {
        var response = await client.GetAsync($"http://{node.Ip}:{node.Port}/status/{id}");
        if (!response.IsSuccessStatusCode)
        {
            string errorBody = await response.Content.ReadAsStringAsync();
            return Results.Text(errorBody, statusCode: (int)response.StatusCode);
        }
        var status = await response.Content.ReadFromJsonAsync<ActionStatus>();
        return Results.Ok(status);
    }
    catch (Exception ex)
    {
        return Results.BadRequest(ex.Message);
    }
});

app.Run();

internal sealed class ControllerOptions
{
    public List<NodeConfig> Nodes { get; set; } = new();
}

internal sealed class NodeConfig
{
    public string Alias { get; set; } = string.Empty;
    public string Ip { get; set; } = "127.0.0.1";
    public int Port { get; set; } = 9222;
    public string ApiKey { get; set; } = "changeme";

    public NodeInfo ToNodeInfo() => new(Alias, Ip, Port, ApiKey);
}

internal sealed class NodeRegistry
{
    private readonly List<NodeInfo> _nodes;

    public IReadOnlyCollection<NodeInfo> Nodes => _nodes;

    public NodeRegistry(IOptions<ControllerOptions> options)
    {
        _nodes = options.Value.Nodes.Select(n => n.ToNodeInfo()).ToList();
    }

    public bool TryGet(string alias, out NodeInfo node)
    {
        node = _nodes.FirstOrDefault(n => n.Alias.Equals(alias, StringComparison.OrdinalIgnoreCase))!;
        return node != null;
    }
}
