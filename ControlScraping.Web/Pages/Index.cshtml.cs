using ControlScraping.Shared;
using ControlScraping.Web.Services;
using Microsoft.AspNetCore.Mvc;
using Microsoft.AspNetCore.Mvc.RazorPages;

namespace ControlScraping.Web.Pages;

public class IndexModel : PageModel
{
    private readonly NodeRegistry _registry;
    private readonly NodeClient _client;
    private readonly ScheduledActionService _scheduler;
    private readonly LogBuffer _log;

    public IndexModel(NodeRegistry registry, NodeClient client, ScheduledActionService scheduler, LogBuffer log)
    {
        _registry = registry;
        _client = client;
        _scheduler = scheduler;
        _log = log;
    }

    public IReadOnlyCollection<NodeInfo> Nodes { get; private set; } = Array.Empty<NodeInfo>();
    public IReadOnlyCollection<NodePingResult> PingResults { get; private set; } = Array.Empty<NodePingResult>();
    public IReadOnlyCollection<string> Logs { get; private set; } = Array.Empty<string>();
    public IReadOnlyCollection<ScheduledAction> Scheduled { get; private set; } = Array.Empty<ScheduledAction>();

    [BindProperty] public List<string> SelectedNodes { get; set; } = new();
    [BindProperty] public string ActionCode { get; set; } = ActionCodes.RunProcess;
    [BindProperty] public string ExecutablePath { get; set; } = "cmd.exe";
    [BindProperty] public string Arguments { get; set; } = "/c echo hola";
    [BindProperty] public string TargetUrl { get; set; } = "https://www.example.com";
    [BindProperty] public string SitemapName { get; set; } = "default";
    [BindProperty] public int TimeoutSeconds { get; set; } = 120;
    [BindProperty] public int DelaySeconds { get; set; } = 0;
    [BindProperty] public int RetryCount { get; set; } = 0;
    [BindProperty] public int RetryDelaySeconds { get; set; } = 30;

    public void OnGet()
    {
        LoadViewData();
    }

    public async Task<IActionResult> OnPostPingAllAsync()
    {
        await PingAllAsync();
        LoadViewData();
        return Page();
    }

    public async Task<IActionResult> OnPostRunAsync()
    {
        if (SelectedNodes.Count == 0)
        {
            ModelState.AddModelError(string.Empty, "Selecciona al menos un nodo.");
            LoadViewData();
            return Page();
        }

        ActionRequest request = BuildRequest();
        if (DelaySeconds > 0)
        {
            DateTimeOffset runAt = DateTimeOffset.UtcNow.AddSeconds(DelaySeconds);
            _scheduler.Schedule(SelectedNodes, request, runAt, RetryCount, RetryDelaySeconds);
            _log.Add($"Programadas {request.ActionCode} en {SelectedNodes.Count} nodos para {runAt.LocalDateTime} con {RetryCount} reintentos cada {RetryDelaySeconds}s");
        }
        else
        {
            foreach (var alias in SelectedNodes)
            {
                if (!_registry.TryGet(alias, out var node))
                {
                    _log.Add($"Nodo {alias} no encontrado");
                    continue;
                }
                var (ok, msg, resp) = await _client.RunAsync(node, request);
                _log.Add(ok
                    ? $"[{alias}] Lanzada {request.ActionCode} (id={resp?.ActionId})"
                    : $"[{alias}] Error lanzando: {msg}");
            }
        }

        LoadViewData();
        return Page();
    }

    private ActionRequest BuildRequest()
    {
        var args = new Dictionary<string, string>();
        switch (ActionCode)
        {
            case ActionCodes.RunProcess:
                args["file"] = ExecutablePath;
                args["arguments"] = Arguments;
                break;
            case ActionCodes.AddSitemap:
            case ActionCodes.RunSitemap:
            case ActionCodes.OpenConsole:
            case ActionCodes.DownloadCsv:
                args["url"] = TargetUrl;
                args["sitemapName"] = SitemapName;
                break;
            default:
                break;
        }
        return new ActionRequest(ActionCode, args, TimeoutSeconds, null);
    }

    private async Task PingAllAsync()
    {
        var tasks = _registry.Nodes.Select(node => _client.PingAsync(node)).ToArray();
        PingResults = await Task.WhenAll(tasks);
        foreach (var result in PingResults)
        {
            _log.Add($"Ping {result.Alias}: {(result.Online ? "ONLINE" : "OFFLINE")} {(result.RttMs >= 0 ? $"{result.RttMs} ms" : "")} {result.Message}");
        }
    }

    private void LoadViewData()
    {
        Nodes = _registry.Nodes;
        Logs = _log.Snapshot();
        Scheduled = _scheduler.Pending();
        if (PingResults.Count == 0)
        {
            PingResults = Array.Empty<NodePingResult>();
        }
    }

    public IActionResult OnPostCancelSchedule(string id)
    {
        if (!string.IsNullOrWhiteSpace(id))
        {
            bool removed = _scheduler.Cancel(id);
            _log.Add(removed ? $"Programacion {id} cancelada" : $"No se encontro programacion {id}");
        }
        LoadViewData();
        return Page();
    }
}
