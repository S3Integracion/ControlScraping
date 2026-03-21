namespace ControlScraping.Web.Services;

public sealed class LogBuffer
{
    private readonly LinkedList<string> _entries = new();
    private readonly object _gate = new();
    private readonly int _maxEntries;

    public LogBuffer(int maxEntries = 200)
    {
        _maxEntries = maxEntries;
    }

    public void Add(string message)
    {
        lock (_gate)
        {
            _entries.AddLast($"[{DateTimeOffset.Now:HH:mm:ss}] {message}");
            while (_entries.Count > _maxEntries)
            {
                _entries.RemoveFirst();
            }
        }
    }

    public IReadOnlyList<string> Snapshot()
    {
        lock (_gate)
        {
            return _entries.ToList();
        }
    }
}
