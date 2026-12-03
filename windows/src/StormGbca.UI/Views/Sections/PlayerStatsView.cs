using System;
using System.Linq;
using Avalonia;
using Avalonia.Controls;
using Avalonia.Layout;
using Avalonia.Media;
using Avalonia.Threading;
using Storm.AuroraFluid.Kit.Controls;
using Storm.AuroraFluid.Kit.Themes;
using StormGbca.Core.Localization;
using StormGbca.UI.Common;

namespace StormGbca.UI.Views.Sections;

public class PlayerStatsView : Grid
{
    private readonly StackPanel _body = new() { Spacing = 10 };
    private readonly TextBlock[] _tabLabels = new TextBlock[3];
    private int _tab;

    public PlayerStatsView()
    {
        Margin = new Thickness(16, 10);
        RowDefinitions = new RowDefinitions("Auto,*");
        var header = new StackPanel { Orientation = Orientation.Horizontal, Spacing = 8, Margin = new Thickness(0, 0, 0, 10) };
        string[] keys = ["StatsTabOverview", "StatsTabAnalytics", "StatsTabByGame"];
        for (int i = 0; i < keys.Length; i++)
        {
            int idx = i;
            var btn = new AuroraVolumetricButton { Height = 32, Padding = new Thickness(14, 0) };
            var lbl = new TextBlock { Text = GbcaLoc.T(keys[i]), FontSize = 12, FontWeight = FontWeight.SemiBold, Foreground = Brushes.White, VerticalAlignment = VerticalAlignment.Center };
            _tabLabels[i] = lbl;
            btn.Content = lbl;
            btn.Click += (_, _) => { _tab = idx; Refresh(); };
            header.Children.Add(btn);
        }
        Children.Add(header);
        var scroll = new ScrollViewer { Content = _body };
        Grid.SetRow(scroll, 1);
        Children.Add(scroll);
        StormGbcaUiState.Instance.Library.LibraryChanged += () => Dispatcher.UIThread.Post(Refresh);
        GbcaLoc.LanguageChanged += _ => Dispatcher.UIThread.Post(() =>
        {
            _tabLabels[0].Text = GbcaLoc.T("StatsTabOverview");
            _tabLabels[1].Text = GbcaLoc.T("StatsTabAnalytics");
            _tabLabels[2].Text = GbcaLoc.T("StatsTabByGame");
            Refresh();
        });
        Refresh();
    }

    public void Refresh()
    {
        _body.Children.Clear();
        var roms = StormGbcaUiState.Instance.Library.AllRoms;
        long totalSec = roms.Sum(r => (long)r.PlayTimeSeconds);
        int played = roms.Count(r => r.PlayTimeSeconds > 0);
        int favs = roms.Count(r => r.IsFavorite);
        if (_tab == 0)
        {
            var card = new AuroraGlassCard { Padding = new Thickness(16) };
            card.Content = new TextBlock
            {
                Text = GbcaLoc.Format("StatsSummaryFmt", roms.Count, played, favs, totalSec / 3600, (totalSec % 3600) / 60),
                FontSize = 13,
                Foreground = StormThemeBrushes.BodyText
            };
            _body.Children.Add(card);
        }
        else if (_tab == 1)
        {
            foreach (var grp in roms.GroupBy(r => r.Platform))
            {
                long pSec = grp.Sum(r => (long)r.PlayTimeSeconds);
                _body.Children.Add(new TextBlock
                {
                    Text = GbcaLoc.Format("StatsPlatformRowFmt", grp.Key, grp.Count(), pSec / 60),
                    FontSize = 12.5,
                    Foreground = StormThemeBrushes.BodyText
                });
            }
        }
        else
        {
            foreach (var r in roms.OrderByDescending(x => x.PlayTimeSeconds).Take(25))
            {
                _body.Children.Add(new TextBlock
                {
                    Text = $"{r.GetDisplayTitle()} - {r.PlayTimeSeconds / 60}m",
                    FontSize = 12,
                    Foreground = StormThemeBrushes.BodyText
                });
            }
        }
    }
}
