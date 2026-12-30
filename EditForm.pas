unit EditForm;

interface

uses
  Windows, Messages, SysUtils, Variants, Classes, Graphics, Controls, Forms,
  Dialogs, DB, ADODB, StdCtrls, ExtCtrls;

type
  TFormEdit = class(TForm)
    ListBox1: TListBox;
    Label1: TLabel;
    Label2: TLabel;
    Label7: TLabel;
    ComboAparelho: TComboBox;
    EditData: TEdit;
    Bevel1: TBevel;
    Button1: TButton;
    Button2: TButton;
    Button3: TButton;
    ADOCommand1: TADOCommand;
    ADODataSet1: TADODataSet;
    Label8: TLabel;
    Bevel2: TBevel;
    GroupBoxUsuario: TGroupBox;
    EditNome: TEdit;
    EditEndereco: TEdit;
    ComboCidade: TComboBox;
    EditRG: TEdit;
    EditTelefone: TEdit;
    Label9: TLabel;
    Label6: TLabel;
    Label5: TLabel;
    Label4: TLabel;
    Label3: TLabel;
    GroupBoxResponsavel: TGroupBox;
    Label10: TLabel;
    EditNomeResp: TEdit;
    Label11: TLabel;
    EditTelefoneResp: TEdit;
    procedure FormShow(Sender: TObject);
    procedure Button2Click(Sender: TObject);
    procedure ListBox1Click(Sender: TObject);
    procedure Button3Click(Sender: TObject);
    procedure Button1Click(Sender: TObject);
    procedure ComboAparelhoKeyPress(Sender: TObject; var Key: Char);
    procedure ComboAparelhoSelect(Sender: TObject);
  private
    { Private declarations }
    IdEmprestimo: string;
  public
    { Public declarations }
    procedure RecarregaDados;
    function Atualizar: Boolean;
    procedure Clear;
  end;

var
  FormEdit: TFormEdit;

implementation

{$R *.dfm}

uses MainForm;

procedure TFormEdit.FormShow(Sender: TObject);
begin
     RecarregaDados;
     Clear;
end;

procedure TFormEdit.RecarregaDados;
begin
    ListBox1.Clear;
    ADOCommand1.CommandText := 'select id, nome from Empresta order by nome,id';
    ADODataSet1.Recordset := ADOCommand1.Execute;

    while not ADODataSet1.Eof do
    begin
         ListBox1.Items.Add(ADODataSet1.FieldByName('Nome').AsString + ' (' +
                            ADODataSet1.FieldByName('Id').AsString + ')');
         ADODataSet1.Next;
    end;
    ADODataSet1.Close;
end;

procedure TFormEdit.Clear;
begin
    ComboAparelho.Text := ''; EditNome.Text := '';
    EditEndereco.Text := ''; ComboCidade.Text := 'Amparo-SP';
    EditRG.Text := ''; EditData.Text := '';
    IdEmprestimo := ''; EditTelefone.Text := '';
    EditNomeResp.Text := ''; EditTelefoneResp.Text := '';
    Button1.Enabled := False;
end;

procedure TFormEdit.Button2Click(Sender: TObject);
begin
     if Button1.Enabled = true then
     begin
        if MessageDlg('Há dados não gravados. Deseja salvar os dados?',mtConfirmation,[mbYes,mbNo],0) = mrYes then
        begin
             if Atualizar then
                Close;
        end
        else
            Close;
     end
     else
         Close;
end;

procedure TFormEdit.ListBox1Click(Sender: TObject);
var texto: String;
    index: integer;
begin
     index := ListBox1.ItemIndex;
     if index >= 0 then
        texto := ListBox1.Items.Strings[index];
     IdEmprestimo := Copy(texto,Pos('(',Texto)+1,Pos(')',Texto)-Pos('(',Texto)-1);

     ADOCommand1.CommandText := 'Select * from Empresta Where Id = ' + IdEmprestimo;
     ADODataSet1.Recordset := ADOCommand1.Execute;

     if not ADODataSet1.Eof then
     begin
        ComboAparelho.Text := ADODataSet1.FieldByName('Aparelho').AsString;
        EditNome.Text := ADODataSet1.FieldByName('Nome').AsString;
        EditEndereco.Text := ADODataSet1.FieldByName('Endereco').AsString;
        ComboCidade.Text := ADODataSet1.FieldByName('Cidade').AsString;
        EditRG.Text := ADODataSet1.FieldByName('RG').AsString;
        EditData.Text := ADODataSet1.FieldByName('DataEmprestimo').AsString;
        EditTelefone.Text := ADODataSet1.FieldByName('Telefone').AsString;
        EditNomeResp.Text := ADODataSet1.FieldByName('Responsavel').AsString;
        EditTelefoneResp.Text := ADODataSet1.FieldByName('TelefoneResponsavel').AsString;
     end;

     ADODataSet1.Close;
     Button1.Enabled := false;
end;

procedure TFormEdit.Button3Click(Sender: TObject);
begin
     if IdEmprestimo <> '' then
     begin
        ADOCommand1.CommandText := 'Delete from Empresta where id=' + IdEmprestimo;
        ADOCommand1.Execute;
        Clear;
        RecarregaDados;
     end;
end;

procedure TFormEdit.Button1Click(Sender: TObject);
begin
    Atualizar;
end;

procedure TFormEdit.ComboAparelhoKeyPress(Sender: TObject; var Key: Char);
begin
     Button1.Enabled := true;
end;

procedure TFormEdit.ComboAparelhoSelect(Sender: TObject);
begin
     Button1.Enabled := true;
end;

function TFormEdit.Atualizar: Boolean;
var Data: TDateTime;
begin
    try
       if IdEmprestimo <> '' then
       begin
           Data := StrToDateTime(EditData.Text);
           ADOCommand1.CommandText := 'update Empresta set ' +
                                      'Aparelho=''' + StringReplace(Trim(ComboAparelho.Text),'''','''''',[rfReplaceAll]) + ''',' +
                                      'Nome=''' + StringReplace(Trim(EditNome.Text),'''','''''',[rfReplaceAll]) + ''',' +
                                      'Endereco=''' + StringReplace(Trim(EditEndereco.Text),'''','''''',[rfReplaceAll]) + ''',' +
                                      'Cidade=''' + StringReplace(Trim(ComboCidade.Text),'''','''''',[rfReplaceAll]) + ''',' +
                                      'RG=''' + StringReplace(Trim(EditRG.Text),'''','''''',[rfReplaceAll]) + ''',' +
                                      'DataEmprestimo=#' + FormatDateTime('yyyy-mm-dd',Data) + '#, ' +
                                      'Telefone=''' + StringReplace(Trim(EditTelefone.Text),'''','''''',[rfReplaceAll]) + ''',' +
                                      'Responsavel=''' + StringReplace(Trim(EditNomeResp.Text),'''','''''',[rfReplaceAll]) + ''',' +
                                      'TelefoneResponsavel=''' + StringReplace(Trim(EditTelefoneResp.Text),'''','''''',[rfReplaceAll]) + ''' ' +
                                      'where Id=' + IdEmprestimo;
           ADOCommand1.Execute;
           ShowMessage('Os dados foram alterados com sucesso.');
           RecarregaDados;
           ListBox1.ItemIndex := ListBox1.Items.IndexOf(Trim(EditNome.Text) + ' (' + IdEmprestimo + ')');
           Button1.Enabled := false;
       end
       else
           Clear;
       Result := true;
    except
        on E:EConvertError do
        begin
            Result := false;
            ShowMessage('''' + EditData.Text + ''' não é uma data válida.');
        end;
        on E:Exception do
        begin
            Result:= false;
            if Pos('zero-length',E.Message) >=0 then
                ShowMessage('Preencha todos os campos antes de gravar as alterações.')
            else
                ShowMessage('Ocorreu um erro no casdatro. Verifique os dados e grave novamente.'#13#10 + E.Message);
        end;
    end;
end;

end.
