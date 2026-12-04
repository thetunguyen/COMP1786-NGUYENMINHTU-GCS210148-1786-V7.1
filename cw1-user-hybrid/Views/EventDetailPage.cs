using EventUserApp.Models;

namespace EventUserApp.Views;

public partial class EventDetailPage : ContentPage
{
    public EventDetailPage(EventItem item)
    {
        InitializeComponent();
        BindingContext = item;
        Title = item.Name;
    }
}