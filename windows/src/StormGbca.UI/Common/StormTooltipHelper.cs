// Copyright (c) 2026 STORM TEAM. All rights reserved.
// Licensed under the Mozilla Public License, Version 2.0 (MPL-2.0).

using Avalonia.Controls;

namespace StormGbca.UI.Common;

public static class StormTooltipHelper
{
    public const int DefaultShowDelayMs = 350;

    public static void Set(
        Control? control,
        string? text,
        PlacementMode placement = PlacementMode.Top,
        int showDelayMs = DefaultShowDelayMs)
    {
        if (control == null) return;
        if (string.IsNullOrWhiteSpace(text))
        {
            ToolTip.SetTip(control, null);
            return;
        }

        ToolTip.SetTip(control, text.Trim());
        ToolTip.SetShowDelay(control, showDelayMs);
        ToolTip.SetPlacement(control, placement);
    }

    public static T WithTip<T>(
        this T control,
        string? text,
        PlacementMode placement = PlacementMode.Top,
        int showDelayMs = DefaultShowDelayMs)
        where T : Control
    {
        Set(control, text, placement, showDelayMs);
        return control;
    }

    public static void SetLocalized(
        Control? control,
        Func<string> textProvider,
        PlacementMode placement = PlacementMode.Top,
        int showDelayMs = DefaultShowDelayMs)
    {
        if (control == null) return;
        Set(control, textProvider(), placement, showDelayMs);
    }
}
