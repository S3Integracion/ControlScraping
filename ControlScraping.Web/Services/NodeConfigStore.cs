using System.Text.Json;
using ControlScraping.Shared;

namespace ControlScraping.Web.Services;

public sealed class NodeConfigStore
{
    private readonly string _configPath;
    private readonly object _gate = new();

    public NodeConfigStore(IConfiguration configuration)
    {
        string? configuredPath = configuration.GetSection("Controller")["ConfigPath"];
        _configPath = string.IsNullOrWhiteSpace(configuredPath)
            ? Path.GetFullPath(Path.Combine(AppContext.BaseDirectory, "data", "controller-nodes.json"))
            : Path.GetFullPath(configuredPath);
        Directory.CreateDirectory(Path.GetDirectoryName(_configPath)!);
    }

    public ControllerConfig Load()
    {
        lock (_gate)
        {
            if (!File.Exists(_configPath))
            {
                var cfg = new ControllerConfig();
                Persist(cfg);
                return cfg;
            }
            string json = File.ReadAllText(_configPath);
            return JsonSerializer.Deserialize<ControllerConfig>(json, JsonOptions()) ?? new ControllerConfig();
        }
    }

    public void Save(ControllerConfig config)
    {
        lock (_gate)
        {
            Persist(config);
        }
    }

    private void Persist(ControllerConfig config)
    {
        string json = JsonSerializer.Serialize(config, JsonOptions());
        File.WriteAllText(_configPath, json);
    }

    private static JsonSerializerOptions JsonOptions() => new()
    {
        WriteIndented = true
    };
}

public sealed class ControllerConfig
{
    public List<NodeConfig> Nodes { get; set; } = new();
}

public sealed class NodeConfig
{
    public string Alias { get; set; } = string.Empty;
    public string Ip { get; set; } = "127.0.0.1";
    public int Port { get; set; } = 9222;
    public string ApiKey { get; set; } = "changeme";

    public NodeInfo ToNodeInfo() => new(Alias, Ip, Port, ApiKey);
}
