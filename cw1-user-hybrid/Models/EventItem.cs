using System.ComponentModel;
using System.Runtime.CompilerServices;

namespace EventUserApp.Models;

public sealed class EventItem : INotifyPropertyChanged
{
    private bool _isFavorite;

    public EventItem(Event evt)
    {
        Event = evt;
        DisplayDate = FormatDate(evt.Date);
    }

    public Event Event { get; }
    public string DisplayDate { get; }
    public long Id => Event.Id;
    public string Name => Event.Name;
    public string Location => Event.Location;
    public string Organiser => Event.Organiser;
    public string Description => Event.Description;
    public string? Email => Event.Email;
    public string? Phone => Event.Phone;
    public string? Type => Event.Type;
    public int SessionCount => Event.Sessions.Count;
    public string Summary => $"{DisplayDate} · {(Location.Length > 0 ? Location : "No location")} · {SessionCount} session(s)";

    public bool IsFavorite
    {
        get => _isFavorite;
        set
        {
            if (_isFavorite == value) return;
            _isFavorite = value;
            OnPropertyChanged();
            OnPropertyChanged(nameof(FavoriteGlyph));
        }
    }

    public string FavoriteGlyph => IsFavorite ? "★" : "☆";

    public event PropertyChangedEventHandler? PropertyChanged;

    public static string FormatDate(string iso)
    {
        if (string.IsNullOrWhiteSpace(iso)) return iso;
        if (iso.Length == 10 && iso[4] == '-' && iso[7] == '-')
            return $"{iso.Substring(8, 2)}/{iso.Substring(5, 2)}/{iso.Substring(0, 4)}";
        return iso;
    }

    private void OnPropertyChanged([CallerMemberName] string? property = null)
        => PropertyChanged?.Invoke(this, new PropertyChangedEventArgs(property));
}