using ControlScraping.Shared;
using ControlScraping.Web.Services;
using Microsoft.AspNetCore.Mvc;

var builder = WebApplication.CreateBuilder(args);

builder.Services.AddRazorPages();
builder.Services.AddSingleton<NodeConfigStore>();
builder.Services.AddSingleton<NodeRegistry>();
builder.Services.AddSingleton<NodeClient>();
builder.Services.AddSingleton<LogBuffer>();
builder.Services.AddSingleton<ScheduleStore>();
builder.Services.AddHostedService<ScheduledActionService>();
builder.Services.AddHttpClient();
builder.Services.AddEndpointsApiExplorer();

var app = builder.Build();

app.UseHttpsRedirection();
app.UseStaticFiles();
app.UseRouting();

app.MapRazorPages();

// API endpoints for programmatic access
app.MapGet("/api/nodes", (NodeRegistry registry) => registry.Nodes);

app.MapGet("/api/nodes/{alias}/ping", async (string alias, NodeRegistry registry, NodeClient client) =>
{
    if (!registry.TryGet(alias, out var node))
    {
        return Results.NotFound();
    }
    var result = await client.PingAsync(node);
    return Results.Ok(result);
});

app.MapPost("/api/nodes/{alias}/run", async (string alias, ActionRequest request, NodeRegistry registry, NodeClient client) =>
{
    if (!registry.TryGet(alias, out var node))
    {
        return Results.NotFound();
    }
    var (ok, msg, resp) = await client.RunAsync(node, request);
    return ok ? Results.Ok(resp) : Results.BadRequest(msg);
});

app.MapGet("/api/nodes/{alias}/status/{id}", async (string alias, string id, NodeRegistry registry, NodeClient client) =>
{
    if (!registry.TryGet(alias, out var node))
    {
        return Results.NotFound();
    }
    var (ok, msg, status) = await client.StatusAsync(node, id);
    return ok ? Results.Ok(status) : Results.BadRequest(msg);
});

app.MapDelete("/api/schedule/{id}", ([FromRoute] string id, [FromServices] ScheduledActionService scheduler) =>
{
    return scheduler.Cancel(id) ? Results.Ok() : Results.NotFound();
});

app.Run();
