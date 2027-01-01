using System.Text.Json;
using System.IO;
using System.Windows;
using System.Windows.Controls;
using System.Windows.Input;
using System.Windows.Media;
using Forms = System.Windows.Forms;
using Microsoft.Win32;
using System.Runtime.InteropServices;
namespace AIMCORE;
public partial class MainWindow : Window
{
    readonly string file=Path.Combine(Environment.GetFolderPath(Environment.SpecialFolder.ApplicationData),"AIMCORE","settings.json");
    readonly OverlayWindow overlay=new();
    readonly Forms.NotifyIcon tray=new();
    CrosshairSettings s=new();
    bool ready;
    const int HOTKEY_ID=441; const uint MOD_NOREPEAT=0x4000;
    [DllImport("user32.dll")] static extern bool RegisterHotKey(IntPtr h,int id,uint mod,uint key);
    [DllImport("user32.dll")] static extern bool UnregisterHotKey(IntPtr h,int id);
    public MainWindow(){InitializeComponent();Directory.CreateDirectory(Path.GetDirectoryName(file)!);try{if(File.Exists(file))s=JsonSerializer.Deserialize<CrosshairSettings>(File.ReadAllText(file))??new();}catch{}; overlay.Show(); tray.Icon=System.Drawing.SystemIcons.Application;tray.Text="AIMCORE — crosshair";var menu=new Forms.ContextMenuStrip();menu.Items.Add("Открыть AIMCORE",null,(_,_)=>ShowWindow());menu.Items.Add("Показать / скрыть",null,(_,_)=>Toggle());menu.Items.Add("Выход",null,(_,_)=>Exit());tray.ContextMenuStrip=menu;tray.DoubleClick+=(_,_)=>ShowWindow();tray.Visible=true;Loaded+=(_,_)=>{ready=true;LoadControls();Apply();var h=new System.Windows.Interop.WindowInteropHelper(this).Handle;RegisterHotKey(h,HOTKEY_ID,MOD_NOREPEAT,(uint)KeyInterop.VirtualKeyFromKey(Key.F8));};}
    readonly string[] presets={"Classic Cross","Dot","Small Cross","Tactical","Circle","Circle + Dot","Valorant Style","CS Style","Neon","Minimal","Diamond","Square","Hollow Square","Four Dots","Dynamic Cross","Sniper","Cyber","Precision","Dual Cross","Custom Cross"};
    void LoadControls(){PresetGrid.Children.Clear();foreach(var p in presets){var b=new System.Windows.Controls.Button{Content=p,MinHeight=42,FontSize=11,Tag=p};b.Click+=(_,_)=>{s.Preset=p;StatusText.Text="Выбран: "+p;Apply();};PresetGrid.Children.Add(b);}ColorBox.Text=s.ColorHex;ScaleSlider.Value=s.Scale;LengthSlider.Value=s.Length;ThicknessSlider.Value=s.Thickness;GapSlider.Value=s.Gap;OpacitySlider.Value=s.Opacity;OutlineSlider.Value=s.Outline;DotCheck.IsChecked=s.ShowDot;DynamicCheck.IsChecked=s.Dynamic;StartupCheck.IsChecked=s.StartWithWindows;}
    void Setting_Changed(object sender,RoutedEventArgs e){if(!ready)return;s.Scale=ScaleSlider.Value;s.Length=LengthSlider.Value;s.Thickness=ThicknessSlider.Value;s.Gap=GapSlider.Value;s.Opacity=OpacitySlider.Value;s.Outline=OutlineSlider.Value;s.ShowDot=DotCheck.IsChecked==true;s.Dynamic=DynamicCheck.IsChecked==true;Apply();}
    void Color_Click(object sender,RoutedEventArgs e){try{var c=(System.Windows.Media.Color)System.Windows.Media.ColorConverter.ConvertFromString(ColorBox.Text);s.ColorHex=c.ToString();Apply();}catch{StatusText.Text="Неверный HEX-цвет";}}
    void Apply(){overlay.Apply(s);Save();DrawPreview();}
    void Save(){try{File.WriteAllText(file,JsonSerializer.Serialize(s,new JsonSerializerOptions{WriteIndented=true}));}catch{}}
    void DrawPreview(){PreviewCanvas.Children.Clear();double cx=180,cy=55,g=s.Gap*1.3,l=s.Length*1.3,t=Math.Max(1,s.Thickness*1.3);var b=new SolidColorBrush(s.Color);void R(double x,double y,double w,double h){var r=new System.Windows.Shapes.Rectangle{Width=w,Height=h,Fill=b};Canvas.SetLeft(r,x);Canvas.SetTop(r,y);PreviewCanvas.Children.Add(r);}if(s.Preset.Contains("Circle")){var e=new System.Windows.Shapes.Ellipse{Width=l*2,Height=l*2,Stroke=b,StrokeThickness=t};Canvas.SetLeft(e,cx-l);Canvas.SetTop(e,cy-l);PreviewCanvas.Children.Add(e);}else{R(cx-g-l,cy-t/2,l,t);R(cx+g,cy-t/2,l,t);R(cx-t/2,cy-g-l,t,l);R(cx-t/2,cy+g,t,l);}if(s.ShowDot)R(cx-t,cy-t,t*2,t*2);}
    void Toggle(){s.ShowCrosshair=!s.ShowCrosshair;Apply();StatusText.Text=s.ShowCrosshair?"Прицел включён":"Прицел скрыт";}
    void Toggle_Click(object sender,RoutedEventArgs e)=>Toggle();
    void Reset_Click(object sender,RoutedEventArgs e){s=new();LoadControls();Apply();}
    void Tray_Click(object sender,RoutedEventArgs e)=>Hide();
    void ShowWindow(){Show();WindowState=WindowState.Normal;Activate();}
    protected override void OnClosing(System.ComponentModel.CancelEventArgs e){e.Cancel=true;Hide();StatusText.Text="Работает в фоне • AIMCORE в системном трее";}
    protected override void OnSourceInitialized(EventArgs e){base.OnSourceInitialized(e);var src=System.Windows.Interop.HwndSource.FromHwnd(new System.Windows.Interop.WindowInteropHelper(this).Handle);src?.AddHook(Hook);}
    IntPtr Hook(IntPtr hwnd,int msg,IntPtr w,IntPtr l,ref bool handled){if(msg==0x0312&&w.ToInt32()==HOTKEY_ID){Toggle();handled=true;}return IntPtr.Zero;}
    void Startup_Changed(object sender,RoutedEventArgs e){if(!ready)return;s.StartWithWindows=StartupCheck.IsChecked==true;try{using var key=Registry.CurrentUser.OpenSubKey(@"Software\Microsoft\Windows\CurrentVersion\Run",true);if(s.StartWithWindows)key?.SetValue("AIMCORE",Environment.ProcessPath ?? System.Reflection.Assembly.GetExecutingAssembly().Location);else key?.DeleteValue("AIMCORE",false);}catch{}Save();}
    void Exit(){UnregisterHotKey(new System.Windows.Interop.WindowInteropHelper(this).Handle,HOTKEY_ID);tray.Visible=false;overlay.Close();System.Windows.Application.Current.Shutdown();}
}