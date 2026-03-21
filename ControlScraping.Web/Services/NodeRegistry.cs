using ControlScraping.Shared;

namespace ControlScraping.Web.Services;

public sealed class NodeRegistry
{
    private readonly NodeConfigStore _store;
    private readonly List<NodeInfo> _nodes;
    private readonly object _gate = new();

    public NodeRegistry(NodeConfigStore store)
    {
        _store = store;
        _nodes = _store.Load().Nodes.Select(n => n.ToNodeInfo()).ToList();
    }

    public IReadOnlyCollection<NodeInfo> Nodes
    {
        get
        {
            lock (_gate)
            {
                return _nodes.ToList();
            }
        }
    }

    public bool TryGet(string alias, out NodeInfo node)
    {
        lock (_gate)
        {
            node = _nodes.FirstOrDefault(n => n.Alias.Equals(alias, StringComparison.OrdinalIgnoreCase))!;
            return node != null;
        }
    }

    public void AddOrUpdate(NodeConfig config)
    {
        lock (_gate)
        {
            int idx = _nodes.FindIndex(n => n.Alias.Equals(config.Alias, StringComparison.OrdinalIgnoreCase));
            NodeInfo info = config.ToNodeInfo();
            if (idx >= 0)
            {
                _nodes[idx] = info;
            }
            else
            {
                _nodes.Add(info);
            }
            Persist();
        }
    }

    public void Remove(string alias)
    {
        lock (_gate)
        {
            _nodes.RemoveAll(n => n.Alias.Equals(alias, StringComparison.OrdinalIgnoreCase));
            Persist();
        }
    }

    private void Persist()
    {
        var cfg = new ControllerConfig
        {
            Nodes = _nodes.Select(n => new NodeConfig
            {
                Alias = n.Alias,
                Ip = n.Ip,
                Port = n.Port,
                ApiKey = n.ApiKey
            }).ToList()
        };
        _store.Save(cfg);
    }
}
