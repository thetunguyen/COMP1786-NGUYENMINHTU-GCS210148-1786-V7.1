using System.Collections.ObjectModel;
using EventUserApp.Models;
using EventUserApp.Services;
using EventUserApp.Views;
using Microsoft.Maui.Storage;

namespace EventUserApp;

public partial class MainPage : ContentPage
{
    private const string FavoritesKey = "favourite_events_v1";

    private readonly EventApi _api;
    private readonly ObservableCollection<EventItem> _events = new();
    private readonly HashSet<string> _favorites = new(StringComparer.Ordinal);
    private readonly List<EventItem> _loaded = new();
    private string _query = "";

    public MainPage(EventApi api)
    {
        _api = api;
        InitializeComponent();
        EventsView.ItemsSource = _events;
        LoadFavorites();
    }

    protected override async void OnAppearing()
    {
        base.OnAppearing();
        await LoadAsync();
    }

    private async Task LoadAsync()
    {
        ErrorLabel.IsVisible = false;
        try
        {
            var remote = await _api.GetEventsAsync();
            _loaded.Clear();
            _loaded.AddRange(remote.Select(evt => new EventItem(evt)));
            ApplyFilter();
        }
        catch (Exception ex)
        {
            ErrorLabel.Text = $"Could not load events: {ex.Message}";
            ErrorLabel.IsVisible = true;
        }
        finally
        {
            RefreshView.IsRefreshing = false;
        }
    }

    private void OnSearchTextChanged(object? sender, TextChangedEventArgs e)
    {
        _query = e.NewTextValue?.Trim() ?? "";
        ApplyFilter();
    }

    private void ApplyFilter()
    {
        IEnumerable<EventItem> visible = _loaded;

        if (!string.IsNullOrEmpty(_query))
        {
            visible = visible.Where(item =>
                item.Name.Contains(_query, StringComparison.OrdinalIgnoreCase) ||
                item.Event.Date.Contains(_query, StringComparison.OrdinalIgnoreCase) ||
                item.DisplayDate.Contains(_query, StringComparison.OrdinalIgnoreCase) ||
                item.Organiser.Contains(_query, StringComparison.OrdinalIgnoreCase));
        }

        _events.Clear();
                foreach (var item in visible.OrderBy(item => item.Event.Date).ThenBy(item => item.Name, StringComparer.OrdinalIgnoreCase))
                {
                    _events.Add(item);
                }

        var favorites = _events.Count(item => item.IsFavorite);
        StatusLabel.Text = $"{_events.Count} shown · {_favorites.Count} favourites · {favorites} favourite(s) shown";
        EmptyLabel.Text = string.IsNullOrEmpty(_query) ? "No events yet" : "No matching events";
    }

    private void OnRefreshing(object? sender, EventArgs e) => _ = LoadAsync();

    private async void OnEventTapped(object? sender, TappedEventArgs e)
    {
        if (e.Parameter is EventItem item)
        {
            await Navigation.PushAsync(new EventDetailPage(item));
        }
    }

    private void OnFavoriteTapped(object? sender, TappedEventArgs e)
    {
        if (e.Parameter is not EventItem item) return;

        if (_favorites.Remove(item.Id.ToString()))
        {
            item.IsFavorite = false;
        }
        else
        {
            _favorites.Add(item.Id.ToString());
            item.IsFavorite = true;
        }

        Preferences.Set(FavoritesKey, string.Join(",", _favorites));
        ApplyFilter();
    }

    private void LoadFavorites()
    {
        var stored = Preferences.Get(FavoritesKey, "");
        foreach (var id in stored.Split(',', StringSplitOptions.RemoveEmptyEntries))
        {
            _favorites.Add(id);
        }
    }
}