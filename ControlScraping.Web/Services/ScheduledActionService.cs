using ControlScraping.Shared;

namespace ControlScraping.Web.Services;

public sealed class ScheduledActionService : IHostedService, IDisposable
{
    private readonly NodeRegistry _registry;
    private readonly NodeClient _client;
    private readonly LogBuffer _log;
    private readonly ScheduleStore _store;
    private List<ScheduledAction> _pending = new();
    private readonly object _gate = new();
    private Timer? _timer;

    public ScheduledActionService(NodeRegistry registry, NodeClient client, LogBuffer log, ScheduleStore store)
    {
        _registry = registry;
        _client = client;
        _log = log;
        _store = store;
        _pending = _store.Load().ToList();
    }

    public Task StartAsync(CancellationToken cancellationToken)
    {
        _timer = new Timer(async _ => await TickAsync(), null, TimeSpan.FromSeconds(1), TimeSpan.FromSeconds(1));
        return Task.CompletedTask;
    }

    public Task StopAsync(CancellationToken cancellationToken)
    {
        _timer?.Change(Timeout.Infinite, 0);
        Persist();
        return Task.CompletedTask;
    }

    public void Dispose()
    {
        _timer?.Dispose();
    }

    public string Schedule(IEnumerable<string> aliases, ActionRequest request, DateTimeOffset when, int retries, int retryDelaySeconds)
    {
        var list = aliases.ToList();
        var item = new ScheduledAction(Guid.NewGuid().ToString("N"), list, request, when, retries, retryDelaySeconds);
        lock (_gate)
        {
            _pending.Add(item);
            Persist();
        }
        _log.Add($"Programada accion {request.ActionCode} en {string.Join(",", list)} para {when.LocalDateTime}");
        return item.Id;
    }

    public IReadOnlyList<ScheduledAction> Pending()
    {
        lock (_gate)
        {
            return _pending.ToList();
        }
    }

    public bool Cancel(string id)
    {
        lock (_gate)
        {
            int removed = _pending.RemoveAll(p => p.Id.Equals(id, StringComparison.OrdinalIgnoreCase));
            if (removed > 0)
            {
                Persist();
                _log.Add($"Programacion cancelada: {id}");
                return true;
            }
            return false;
        }
    }

    private async Task TickAsync()
    {
        List<ScheduledAction> due;
        lock (_gate)
        {
            var now = DateTimeOffset.UtcNow;
            due = _pending.Where(p => p.RunAtUtc <= now).ToList();
            if (due.Count > 0)
            {
                _pending.RemoveAll(p => p.RunAtUtc <= now);
                Persist();
            }
        }

        foreach (var item in due)
        {
            await DispatchAsync(item);
        }
    }

    private async Task DispatchAsync(ScheduledAction item)
    {
        foreach (var alias in item.Aliases)
        {
            if (!_registry.TryGet(alias, out var node))
            {
                _log.Add($"[Sched] Nodo {alias} no encontrado");
                continue;
            }
            var (ok, msg, resp) = await _client.RunAsync(node, item.Request);
            if (ok)
            {
                _log.Add($"[Sched] {alias} accion {item.Request.ActionCode} lanzada (id={resp?.ActionId})");
            }
            else
            {
                _log.Add($"[Sched] {alias} fallo lanzar accion: {msg}");
            }
        }

        if (item.RetriesRemaining > 0)
        {
            var retryItem = item with
            {
                RetriesRemaining = item.RetriesRemaining - 1,
                RunAtUtc = DateTimeOffset.UtcNow.AddSeconds(Math.Max(1, item.RetryDelaySeconds))
            };
            lock (_gate)
            {
                _pending.Add(retryItem);
                Persist();
            }
            _log.Add($"[Sched] Reintentando {item.Request.ActionCode} en {string.Join(",", item.Aliases)} en {retryItem.RetryDelaySeconds}s (restan {retryItem.RetriesRemaining} reintentos)");
        }
    }

    private void Persist()
    {
        _store.Save(_pending);
    }
}

public sealed record ScheduledAction(string Id, List<string> Aliases, ActionRequest Request, DateTimeOffset RunAtUtc, int RetriesRemaining, int RetryDelaySeconds);
