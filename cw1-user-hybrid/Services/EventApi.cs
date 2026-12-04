using System.Text.Json;
using EventUserApp.Models;

namespace EventUserApp.Services;

public sealed class EventApi
{
    private static readonly JsonSerializerOptions JsonOptions = new()
    {
        PropertyNameCaseInsensitive = true,
    };

    private readonly HttpClient _http;

    public EventApi(HttpClient http)
    {
        _http = http;
    }

    public async Task<List<Event>> GetEventsAsync(CancellationToken cancellationToken = default)
    {
        using var response = await _http.GetAsync("api/events", cancellationToken);
        var body = await response.Content.ReadAsStringAsync(cancellationToken);
        if (!response.IsSuccessStatusCode)
        {
            throw new HttpRequestException(
                $"Server returned {(int)response.StatusCode}: {Truncate(body)}");
        }
        using var document = JsonDocument.Parse(body);
        var root = document.RootElement;
        JsonElement events = root.ValueKind == JsonValueKind.Array ? root : root.GetProperty("events");
        return JsonSerializer.Deserialize<List<Event>>(events.GetRawText(), JsonOptions) ?? new List<Event>();
    }

    private static string Truncate(string value, int max = 200)
        => value.Length <= max ? value : value[..max];
}