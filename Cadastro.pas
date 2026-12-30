unit Cadastro;

interface

uses
  Windows, Messages, SysUtils, Variants, Classes, Graphics, Controls, Forms,
  Dialogs, StdCtrls, ExtCtrls, Mask, ADODB, Buttons;

type
  TFormCadastro = class(TForm)
    ComboAparelho: TComboBox;
    LbAparelho: TLabel;
    LbDataEmprestimo: TLabel;
    Label7: TLabel;
    Bevel1: TBevel;
    BtGravar: TButton;
    BtSair: TButton;
    ADOCommand1: TADOCommand;
    EditData: TEdit;
    BtLimpar: TButton;
    GroupBoxUsuario: TGroupBox;
    LbNome: TLabel;
    EditNome: TEdit;
    LbEndereco: TLabel;
    EditEndereco: TEdit;
    LbCidade: TLabel;
    ComboCidade: TComboBox;
    LbTelefone: TLabel;
    EditTelefone: TEdit;
    GroupBoxResponsavel: TGroupBox;
    LbNomeResp: TLabel;
    EditNomeResp: TEdit;
    LbEnderecoResp: TLabel;
    EditTelefoneResp: TEdit;
    SpeedButton1: TSpeedButton;
    LbRG: TLabel;
    EditRG: TEdit;
    procedure BtSairClick(Sender: TObject);
    procedure BtGravarClick(Sender: TObject);
    procedure BtLimparClick(Sender: TObject);
    procedure FormShow(Sender: TObject);
    procedure SpeedButton1Click(Sender: TObject);
  private
    { Private declarations }
  public
    { Public declarations }
    procedure Clear;
    function Salvar: Boolean;
  end;

var
  FormCadastro: TFormCadastro;

implementation

{$R *.dfm}

uses MainForm;

procedure TFormCadastro.BtSairClick(Sender: TObject);
begin
     if not ((ComboAparelho.Text = '') and (EditNome.Text = '') and
        (EditEndereco.Text = '') and
        ((ComboCidade.Text = '') or (ComboCidade.Text = 'Amparo-SP')) and
        (EditRG.Text = '') and (EditData.Text = '') and (EditTelefone.Text = '') and
        (EditNomeResp.Text = '') and (EditTelefoneResp.Text = '')) then
     begin
           if MessageDlg('Há dados não gravados. Deseja salvar os dados?',mtConfirmation,[mbYes,mbNo],0) = mrYes then
           begin
                if Salvar then
                   Close;
           end
           else
               Close;
     end
     else
         Close;
end;

procedure TFormCadastro.BtGravarClick(Sender: TObject);
begin
     Salvar;
end;

procedure TFormCadastro.BtLimparClick(Sender: TObject);
begin
     Clear;
end;

procedure TFormCadastro.Clear;
begin
    ComboAparelho.Text := '';
    EditNome.Text := '';
    EditEndereco.Text := '';
    ComboCidade.Text := 'Amparo-SP';
    EditRG.Text := '';
    EditData.Text := '';
    EditTelefone.Text := '';
    EditNomeResp.Text := '';
    EditTelefoneResp.Text := '';
end;

procedure TFormCadastro.FormShow(Sender: TObject);
begin
    Clear;
end;

function TFormCadastro.Salvar: Boolean;
var Data: TDateTime;
begin
     try
         Data := StrToDateTime(EditData.Text);
         ADOCommand1.CommandText := 'insert into Empresta ' +
                                    '(Aparelho, Cidade, DataEmprestimo, Endereco, Nome, RG, Telefone, Responsavel, TelefoneResponsavel) ' +
                                    'values (''' + StringReplace(Trim(ComboAparelho.Text),'''','''''',[rfReplaceAll]) + ''',''' +
                                    StringReplace(Trim(ComboCidade.Text),'''','''''',[rfReplaceAll]) + ''',#' +
                                    FormatDateTime('yyyy-mm-dd',Data) + '#,''' +
                                    StringReplace(Trim(EditEndereco.Text),'''','''''',[rfReplaceAll]) + ''',''' +
                                    StringReplace(Trim(EditNome.Text),'''','''''',[rfReplaceAll]) + ''',''' +
                                    StringReplace(Trim(EditRG.Text),'''','''''',[rfReplaceAll]) + ''',''' +
                                    StringReplace(Trim(EditTelefone.Text),'''','''''',[rfReplaceAll]) + ''',''' +
                                    StringReplace(Trim(EditNomeResp.Text),'''','''''',[rfReplaceAll]) + ''',''' +
                                    StringReplace(Trim(EditTelefoneResp.Text),'''','''''',[rfReplaceAll]) + ''')';
         ADOCommand1.Execute;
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
            Result := false;
            if Pos('zero-length',E.Message) >=0 then
                ShowMessage('Preencha todos os campos antes de gravar os dados.')
            else
                ShowMessage('Ocorreu um erro no casdatro. Verifique os dados e grave novamente.'#13#10 + E.Message);
        end;
     end;
end;

procedure TFormCadastro.SpeedButton1Click(Sender: TObject);
begin
    EditNomeResp.Text := EditNome.Text;
    EditTelefoneResp.Text := EditTelefone.Text;
end;

end.
