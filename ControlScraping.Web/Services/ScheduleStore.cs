using System.Text.Json;

namespace ControlScraping.Web.Services;

public sealed class ScheduleStore
{
    private readonly string _path;
    private readonly object _gate = new();

    public ScheduleStore(IConfiguration configuration)
    {
        string baseDir = AppContext.BaseDirectory;
        string configured = configuration.GetSection("Controller")["SchedulePath"] ?? string.Empty;
        _path = string.IsNullOrWhiteSpace(configured)
            ? Path.GetFullPath(Path.Combine(baseDir, "data", "scheduled-actions.json"))
            : Path.GetFullPath(configured);
        Directory.CreateDirectory(Path.GetDirectoryName(_path)!);
    }

    public IEnumerable<ScheduledAction> Load()
    {
        lock (_gate)
        {
            if (!File.Exists(_path))
            {
                return Enumerable.Empty<ScheduledAction>();
            }
            string json = File.ReadAllText(_path);
            return JsonSerializer.Deserialize<List<ScheduledAction>>(json, Options()) ?? Enumerable.Empty<ScheduledAction>();
        }
    }

    public void Save(IEnumerable<ScheduledAction> actions)
    {
        lock (_gate)
        {
            string json = JsonSerializer.Serialize(actions, Options());
            File.WriteAllText(_path, json);
        }
    }

    private static JsonSerializerOptions Options() => new()
    {
        WriteIndented = true
    };
}
