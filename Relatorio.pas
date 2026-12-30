unit Relatorio;

interface

uses
  Windows, Messages, SysUtils, Variants, Classes, Graphics, Controls, Forms,
  Dialogs, DB, ADODB, StdCtrls, StrUtils, ExtCtrls, RpBase, RpSystem,
  RpRave, RpDefine, CheckLst, QRPrntr;

type
  TFormRelatorio = class(TForm)
    Label1: TLabel;
    Memo1: TMemo;
    ADOCommand1: TADOCommand;
    ADODataSet1: TADODataSet;
    Bevel2: TBevel;
    Label8: TLabel;
    Button1: TButton;
    Button2: TButton;
    Edit1: TEdit;
    Label2: TLabel;
    RvProject1: TRvProject;
    ADODataSet2: TADODataSet;
    CbOrdenacao: TComboBox;
    Label3: TLabel;
    ADODataSet3: TADODataSet;
    CheckListBox1: TCheckListBox;
    Label4: TLabel;
    procedure FormShow(Sender: TObject);
    procedure Button1Click(Sender: TObject);
    procedure Button2Click(Sender: TObject);
  private
    { Private declarations }
  public
    { Public declarations }
  end;

var
  FormRelatorio: TFormRelatorio;

implementation

{$R *.dfm}

uses MainForm, VisRelatorio, RvDLADO, RVClass, RVProj, RVCsStd;

procedure TFormRelatorio.FormShow(Sender: TObject);
var Aparelho, Nome, DataEmprestimo, Total, Pontos, Linha: String;
var Id: Integer;
begin
    Memo1.Lines.Clear;
    Memo1.Lines.Add('Aparelhos .......................... Qtde');
    Memo1.Lines.Add('');

    ADOCommand1.CommandText := 'select Aparelho, Count(Aparelho) as Total from Empresta ' +
                               'group by Aparelho order by Count(Aparelho)';
    ADODataSet1.Recordset := ADOCommand1.Execute;

    While not ADODataSet1.Eof do
    begin
         Aparelho := Trim(ADODataSet1.FieldByName('Aparelho').AsString);
         Total := RightStr('000' + ADODataSet1.FieldByName('Total').AsString,3);
         Pontos := DupeString('....',9);
         Linha := LeftStr(Aparelho + ' ' + Pontos,36) + ' ' + Total;
         Memo1.Lines.Add(Linha);
         ADODataSet1.Next;
    end;

    ADODataSet1.Close;

    ADOCommand1.CommandText := 'select Count(Aparelho) as Total from Empresta';
    ADODataSet1.Recordset := ADOCommand1.Execute;

    Memo1.Lines.Add('----------------------------------------');
    Memo1.Lines.Add('Total .............................. ' + RightStr('000' + ADODataSet1.FieldByName('Total').AsString,3));

    ADODataSet1.Close;

    ADODataSet3.Active := false;
    CheckListBox1.Items.Clear;
    ADODataSet3.Active := true;

    While not ADODataSet3.Eof do
    begin
       Id :=  ADODataSet3.FieldByName('Id').AsInteger;
       Aparelho := Trim(ADODataSet3.FieldByName('Aparelho').AsString);
       Nome := Trim(ADODataSet3.FieldByName('Nome').AsString);
       DataEmprestimo := Trim(ADODataSet3.FieldByName('DataEmprestimo').AsString);
       CheckListBox1.Items.AddObject(Nome + ' - ' + Aparelho + ' - ' + DataEmprestimo, TObject(Id));
       ADODataSet3.Next;
    end;
end;

procedure TFormRelatorio.Button1Click(Sender: TObject);
begin
    Close;
end;

procedure TFormRelatorio.Button2Click(Sender: TObject);
var MyPage: TRavePage;
    MyText: TRaveText;
    i: Integer;
    ids: String;
begin
    FormVisRelatorio.QRLabel9.Caption := Edit1.Text;
    ADODataSet2.Active := false;

    ids := '';
    For i := 0 to CheckListBox1.Items.Count - 1 do
    begin
      If CheckListBox1.Checked[i] then
      begin
        If ids = '' then
          ids := IntToStr(Integer(CheckListBox1.Items.Objects[i]))
        else
          ids := ids + ',' + IntToStr(Integer(CheckListBox1.Items.Objects[i]));
      end;
    end;

    if ids <> '' then
    begin
      ids := 'WHERE Id in (' + ids + ') ';
    end;

     if CbOrdenacao.Text = 'Aparelho' then
     begin
        ADODataSet2.CommandText := 'SELECT * FROM Empresta ' + ids + 'ORDER BY Aparelho, Nome';
     end;
     if CbOrdenacao.Text = 'Nome' then
     begin
        ADODataSet2.CommandText := 'SELECT * FROM Empresta ' + ids + 'ORDER BY Nome, Aparelho';
     end;
     if CbOrdenacao.Text = 'Data a partir do mais antigo' then
     begin
        ADODataSet2.CommandText := 'SELECT * FROM Empresta ' + ids + 'ORDER BY DataEmprestimo, Nome, Aparelho';
     end;
     if CbOrdenacao.Text = 'Data a partir do mais recente' then
     begin
        ADODataSet2.CommandText := 'SELECT * FROM Empresta ' + ids + 'ORDER BY DataEmprestimo DESC, Nome, Aparelho';
     end;


     ADODataSet2.Active := true;
     FormVisRelatorio.QuickRep1.PreviewInitialState := wsMaximized;
     FormVisRelatorio.QuickRep1.PrevInitialZoom := qrZoomToWidth;
     FormVisRelatorio.QuickRep1.Preview;
    {
    RvProject1.Open;
    MyPage := RvProject1.ProjMan.FindRaveComponent('Report1.Page1',nil) as TRavePage;
    MyText := RvProject1.ProjMan.FindRaveComponent('Text4',MyPage) as TRaveText;
    MyText.Text := Edit1.Text;
    RvProject1.Execute;
    RvProject1.Close;
    }
end;

end.
