using System.Windows.Media;
namespace AIMCORE;
public sealed class CrosshairSettings
{
    public string Preset { get; set; } = "Classic Cross";
    public string ColorHex { get; set; } = "#FF35F2A5";
    public double Scale { get; set; } = 1;
    public double Length { get; set; } = 10;
    public double Thickness { get; set; } = 2;
    public double Gap { get; set; } = 5;
    public double Opacity { get; set; } = 1;
    public double Outline { get; set; } = 1;
    public bool ShowDot { get; set; }
    public bool Dynamic { get; set; }
    public bool ShowCrosshair { get; set; } = true;
    public bool StartWithWindows { get; set; }
    public System.Windows.Media.Color Color => (System.Windows.Media.Color)System.Windows.Media.ColorConverter.ConvertFromString(ColorHex);
}