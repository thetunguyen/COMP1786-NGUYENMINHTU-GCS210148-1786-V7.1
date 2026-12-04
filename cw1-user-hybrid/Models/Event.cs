namespace EventUserApp.Models;

public sealed class Event
{
    public long Id { get; set; }
    public string ClientId { get; set; } = "";
    public string Name { get; set; } = "";
    public string Date { get; set; } = "";
    public string Location { get; set; } = "";
    public string Organiser { get; set; } = "";
    public string Description { get; set; } = "";
    public string? Email { get; set; }
    public string? Phone { get; set; }
    public string? Type { get; set; }
    public long UpdatedAt { get; set; }
    public List<Session> Sessions { get; set; } = new();
}

public sealed class Session
{
    public long Id { get; set; }
    public string ClientId { get; set; } = "";
    public long EventId { get; set; }
    public string Name { get; set; } = "";
    public string Time { get; set; } = "";
    public string? Speaker { get; set; }
    public string? Room { get; set; }
    public string? Type { get; set; }
    public string? Description { get; set; }
    public long UpdatedAt { get; set; }
}