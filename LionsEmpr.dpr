program LionsEmpr;

uses
  Forms,
  MainForm in 'MainForm.pas' {FormMain},
  Cadastro in 'Cadastro.pas' {FormCadastro},
  EditForm in 'EditForm.pas' {FormEdit},
  Relatorio in 'Relatorio.pas' {FormRelatorio},
  VisRelatorio in 'VisRelatorio.pas' {FormVisRelatorio};

//SysUtils,
  //RpDefine;

{$R *.res}

begin
  // Essa linha serve para resolver o problema de ter o
  // mesmo projeto do relatório aberto em dois lugares ao
  // mesmo tempo
  //RpDefine.DataID := IntToStr( Application.Handle );
  Application.Initialize;
  Application.CreateForm(TFormMain, FormMain);
  Application.CreateForm(TFormCadastro, FormCadastro);
  Application.CreateForm(TFormEdit, FormEdit);
  Application.CreateForm(TFormRelatorio, FormRelatorio);
  Application.CreateForm(TFormVisRelatorio, FormVisRelatorio);
  Application.Run;
end.
