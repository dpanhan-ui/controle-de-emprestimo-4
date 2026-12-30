unit MainForm;

interface

uses
  Windows, Messages, SysUtils, Variants, Classes, Graphics, Controls, Forms,
  Dialogs, DB, ADODB, StdCtrls, ExtCtrls;

type
  TFormMain = class(TForm)
    ADOConnection1: TADOConnection;
    Button1: TButton;
    Button2: TButton;
    Button3: TButton;
    Image1: TImage;
    Button4: TButton;
    procedure Button1Click(Sender: TObject);
    procedure Button2Click(Sender: TObject);
    procedure Button3Click(Sender: TObject);
    procedure Button4Click(Sender: TObject);
  private
    { Private declarations }
  public
    { Public declarations }
  end;

var
  FormMain: TFormMain;

implementation

{$R *.dfm}

uses Cadastro, EditForm, Relatorio;

procedure TFormMain.Button1Click(Sender: TObject);
begin
    FormCadastro.ShowModal;
end;

procedure TFormMain.Button2Click(Sender: TObject);
begin
    FormEdit.ShowModal;
end;

procedure TFormMain.Button3Click(Sender: TObject);
begin
    FormRelatorio.ShowModal;
end;

procedure TFormMain.Button4Click(Sender: TObject);
begin
    Close;
end;

end.
