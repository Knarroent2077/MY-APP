using System.Windows;
using System.Windows.Controls;
using System.Windows.Interop;
using System.Windows.Media;
using System.Windows.Shapes;
using System.Windows.Threading;
using System.Runtime.InteropServices;
namespace AIMCORE;
public partial class OverlayWindow : Window
{
    const int GWL_EXSTYLE=-20, WS_EX_TRANSPARENT=0x20, WS_EX_TOOLWINDOW=0x80, WS_EX_LAYERED=0x80000;
    [DllImport("user32.dll")] static extern int GetWindowLong(IntPtr h,int n);
    [DllImport("user32.dll")] static extern int SetWindowLong(IntPtr h,int n,int v);
    readonly DispatcherTimer timer = new() { Interval=TimeSpan.FromMilliseconds(40) };
    CrosshairSettings settings = new();
    double phase;
    public OverlayWindow(){ InitializeComponent(); Loaded += (_,_)=>{ var h=new WindowInteropHelper(this).Handle; SetWindowLong(h,GWL_EXSTYLE,GetWindowLong(h,GWL_EXSTYLE)|WS_EX_TRANSPARENT|WS_EX_TOOLWINDOW|WS_EX_LAYERED); Fit(); timer.Tick+=(_,_)=>{phase+=.08; Draw();}; timer.Start(); }; }
    void Fit(){ Left=SystemParameters.VirtualScreenLeft; Top=SystemParameters.VirtualScreenTop; Width=SystemParameters.VirtualScreenWidth; Height=SystemParameters.VirtualScreenHeight; }
    public void Apply(CrosshairSettings s){settings=s; Visibility=s.ShowCrosshair?Visibility.Visible:Visibility.Hidden; Draw();}
    void Draw()
    {
        if(!IsLoaded)return; DrawingCanvas.Children.Clear(); if(!settings.ShowCrosshair)return;
        double cx=Width/2, cy=Height/2, sc=settings.Scale*(settings.Dynamic?1+Math.Sin(phase)*.07:1);
        double len=settings.Length*sc, gap=settings.Gap*sc, thick=settings.Thickness*sc;
        var col=settings.Color; col.A=(byte)(255*Math.Clamp(settings.Opacity,0,1)); var brush=new SolidColorBrush(col);
        var outline=new SolidColorBrush(System.Windows.Media.Color.FromArgb((byte)(col.A*.8),0,0,0));
        void Rect(double x,double y,double w,double h){ if(settings.Outline>0){var o=new System.Windows.Shapes.Rectangle{Width=w+settings.Outline*2,Height=h+settings.Outline*2,Fill=outline};Canvas.SetLeft(o,x-settings.Outline);Canvas.SetTop(o,y-settings.Outline);DrawingCanvas.Children.Add(o);} var r=new System.Windows.Shapes.Rectangle{Width=w,Height=h,Fill=brush};Canvas.SetLeft(r,x);Canvas.SetTop(r,y);DrawingCanvas.Children.Add(r);}
        switch(settings.Preset){
        case "Dot": case "Precision": case "Neon": Rect(cx-thick,cy-thick,thick*2,thick*2); break;
        case "Circle": case "Circle + Dot": var e=new System.Windows.Shapes.Ellipse{Width=len*2,Height=len*2,Stroke=brush,StrokeThickness=thick};Canvas.SetLeft(e,cx-len);Canvas.SetTop(e,cy-len);DrawingCanvas.Children.Add(e); if(settings.Preset=="Circle + Dot"||settings.ShowDot)Rect(cx-thick,cy-thick,thick*2,thick*2); break;
        case "Diamond": var d=new System.Windows.Shapes.Polygon{Points=new System.Windows.Media.PointCollection{new(0,-len),new(len,0),new(0,len),new(-len,0)},Stroke=brush,StrokeThickness=thick};d.RenderTransform=new TranslateTransform(cx,cy);DrawingCanvas.Children.Add(d);break;
        case "Square": case "Hollow Square": var q=new System.Windows.Shapes.Rectangle{Width=len*2,Height=len*2,Stroke=brush,StrokeThickness=thick,Fill=System.Windows.Media.Brushes.Transparent};Canvas.SetLeft(q,cx-len);Canvas.SetTop(q,cy-len);DrawingCanvas.Children.Add(q);break;
        default:
            if(settings.Preset=="Four Dots"){foreach(var (x,y) in new[]{(-gap*1.5,0d),(gap*1.5,0d),(0d,-gap*1.5),(0d,gap*1.5)})Rect(cx+x-thick,cy+y-thick,thick*2,thick*2);}
            else {Rect(cx-gap-len,cy-thick/2,len,thick);Rect(cx+gap,cy-thick/2,len,thick);Rect(cx-thick/2,cy-gap-len,thick,len);Rect(cx-thick/2,cy+gap,thick,len);}
            if(settings.ShowDot)Rect(cx-thick,cy-thick,thick*2,thick*2); break;
        }
    }
}