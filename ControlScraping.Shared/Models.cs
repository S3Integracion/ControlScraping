using System;
using System.Collections.Generic;

namespace ControlScraping.Shared;

public record NodeInfo(string Alias, string Ip, int Port, string ApiKey);

public record NodePingResult(string Alias, bool Online, long RttMs, string? Message);

public enum ActionState
{
    Pending,
    Running,
    Success,
    Fail,
    Timeout
}

public static class ActionCodes
{
    public const string RunProcess = "RunProcess";
    public const string AddSitemap = "AddSitemap";
    public const string RunSitemap = "RunSitemap";
    public const string OpenConsole = "OpenConsole";
    public const string DownloadCsv = "DownloadCsv";
}

public record ActionRequest(
    string ActionCode,
    Dictionary<string, string>? Args = null,
    int TimeoutSeconds = 120,
    string? CorrelationId = null);

public record ActionResponse(string ActionId);

public record ActionStatus(
    string ActionId,
    ActionState State,
    DateTimeOffset StartedAt,
    DateTimeOffset? FinishedAt,
    string? Stdout,
    string? Stderr,
    string? Error);
