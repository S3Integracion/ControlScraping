using System.Net.Http.Json;
using ControlScraping.Shared;

namespace ControlScraping.Web.Services;

public sealed class NodeClient
{
    private readonly IHttpClientFactory _factory;

    public NodeClient(IHttpClientFactory factory)
    {
        _factory = factory;
    }

    public async Task<NodePingResult> PingAsync(NodeInfo node, CancellationToken cancellationToken = default)
    {
        var client = Create(node);
        client.Timeout = TimeSpan.FromSeconds(3);
        var sw = System.Diagnostics.Stopwatch.StartNew();
        try
        {
            var response = await client.GetAsync($"http://{node.Ip}:{node.Port}/ping", cancellationToken);
            sw.Stop();
            string body = await response.Content.ReadAsStringAsync(cancellationToken);
            bool ok = response.IsSuccessStatusCode;
            long rtt = ok ? sw.ElapsedMilliseconds : -1;
            return new NodePingResult(node.Alias, ok, rtt, ok ? body : response.StatusCode.ToString());
        }
        catch (Exception ex)
        {
            sw.Stop();
            return new NodePingResult(node.Alias, false, -1, ex.Message);
        }
    }

    public async Task<(bool Ok, string Message, ActionResponse? Response)> RunAsync(NodeInfo node, ActionRequest request, CancellationToken cancellationToken = default)
    {
        var client = Create(node);
        try
        {
            var response = await client.PostAsJsonAsync($"http://{node.Ip}:{node.Port}/run", request, cancellationToken);
            string body = await response.Content.ReadAsStringAsync(cancellationToken);
            if (!response.IsSuccessStatusCode)
            {
                return (false, body, null);
            }
            var parsed = await response.Content.ReadFromJsonAsync<ActionResponse>(cancellationToken: cancellationToken);
            return (true, body, parsed);
        }
        catch (Exception ex)
        {
            return (false, ex.Message, null);
        }
    }

    public async Task<(bool Ok, string Message, ActionStatus? Status)> StatusAsync(NodeInfo node, string actionId, CancellationToken cancellationToken = default)
    {
        var client = Create(node);
        try
        {
            var response = await client.GetAsync($"http://{node.Ip}:{node.Port}/status/{actionId}", cancellationToken);
            string body = await response.Content.ReadAsStringAsync(cancellationToken);
            if (!response.IsSuccessStatusCode)
            {
                return (false, body, null);
            }
            var parsed = await response.Content.ReadFromJsonAsync<ActionStatus>(cancellationToken: cancellationToken);
            return (true, body, parsed);
        }
        catch (Exception ex)
        {
            return (false, ex.Message, null);
        }
    }

    private HttpClient Create(NodeInfo node)
    {
        var client = _factory.CreateClient();
        client.DefaultRequestHeaders.Add("X-API-KEY", node.ApiKey);
        return client;
    }
}
