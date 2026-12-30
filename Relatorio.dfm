object FormRelatorio: TFormRelatorio
  Left = 251
  Top = 128
  BorderIcons = [biSystemMenu, biMinimize]
  BorderStyle = bsSingle
  Caption = 'Estat'#237'sticas e Relat'#243'rios'
  ClientHeight = 695
  ClientWidth = 727
  Color = clBtnFace
  Font.Charset = DEFAULT_CHARSET
  Font.Color = clWindowText
  Font.Height = -11
  Font.Name = 'MS Sans Serif'
  Font.Style = []
  OldCreateOrder = False
  Position = poScreenCenter
  OnShow = FormShow
  PixelsPerInch = 96
  TextHeight = 13
  object Label1: TLabel
    Left = 16
    Top = 48
    Width = 304
    Height = 25
    Caption = 'Informa'#231#245'es sobre os empr'#233'timos: '
    Font.Charset = DEFAULT_CHARSET
    Font.Color = clWindowText
    Font.Height = -21
    Font.Name = 'MS Sans Serif'
    Font.Style = []
    ParentFont = False
  end
  object Bevel2: TBevel
    Left = 8
    Top = 16
    Width = 505
    Height = 25
    Shape = bsBottomLine
  end
  object Label8: TLabel
    Left = 8
    Top = 8
    Width = 242
    Height = 24
    Caption = 'Estat'#237'sticas e Relat'#243'rios'
    Font.Charset = ANSI_CHARSET
    Font.Color = clWindowText
    Font.Height = -21
    Font.Name = 'Arial Rounded MT Bold'
    Font.Style = [fsBold]
    ParentFont = False
  end
  object Label2: TLabel
    Left = 24
    Top = 312
    Width = 148
    Height = 25
    Caption = 'Data do relat'#243'rio:'
    Font.Charset = DEFAULT_CHARSET
    Font.Color = clWindowText
    Font.Height = -21
    Font.Name = 'MS Sans Serif'
    Font.Style = []
    ParentFont = False
  end
  object Label3: TLabel
    Left = 24
    Top = 376
    Width = 104
    Height = 25
    Caption = 'Ordena'#231#227'o:'
    Font.Charset = DEFAULT_CHARSET
    Font.Color = clWindowText
    Font.Height = -21
    Font.Name = 'MS Sans Serif'
    Font.Style = []
    ParentFont = False
  end
  object Label4: TLabel
    Left = 24
    Top = 440
    Width = 123
    Height = 25
    Caption = 'Listar apenas:'
    Font.Charset = DEFAULT_CHARSET
    Font.Color = clWindowText
    Font.Height = -21
    Font.Name = 'MS Sans Serif'
    Font.Style = []
    ParentFont = False
  end
  object Memo1: TMemo
    Left = 16
    Top = 72
    Width = 689
    Height = 225
    Font.Charset = ANSI_CHARSET
    Font.Color = clWindowText
    Font.Height = -21
    Font.Name = 'Courier New'
    Font.Style = []
    ParentFont = False
    ReadOnly = True
    ScrollBars = ssVertical
    TabOrder = 0
  end
  object Button1: TButton
    Left = 512
    Top = 640
    Width = 97
    Height = 33
    Caption = '&Sair'
    Font.Charset = DEFAULT_CHARSET
    Font.Color = clWindowText
    Font.Height = -21
    Font.Name = 'MS Sans Serif'
    Font.Style = [fsBold]
    ParentFont = False
    TabOrder = 3
    OnClick = Button1Click
  end
  object Button2: TButton
    Left = 88
    Top = 640
    Width = 337
    Height = 33
    Caption = '&Visualizar e Imprimir Relat'#243'rio'
    Font.Charset = DEFAULT_CHARSET
    Font.Color = clWindowText
    Font.Height = -21
    Font.Name = 'MS Sans Serif'
    Font.Style = [fsBold]
    ParentFont = False
    TabOrder = 2
    OnClick = Button2Click
  end
  object Edit1: TEdit
    Left = 24
    Top = 336
    Width = 473
    Height = 33
    Font.Charset = DEFAULT_CHARSET
    Font.Color = clWindowText
    Font.Height = -21
    Font.Name = 'MS Sans Serif'
    Font.Style = []
    ParentFont = False
    TabOrder = 1
    Text = 'Amparo, '
  end
  object CbOrdenacao: TComboBox
    Left = 24
    Top = 400
    Width = 473
    Height = 33
    Style = csDropDownList
    Font.Charset = DEFAULT_CHARSET
    Font.Color = clWindowText
    Font.Height = -21
    Font.Name = 'MS Sans Serif'
    Font.Style = []
    ItemHeight = 25
    ItemIndex = 0
    ParentFont = False
    TabOrder = 4
    Text = 'Nome'
    Items.Strings = (
      'Nome'
      'Aparelho'
      'Data a partir do mais antigo'
      'Data a partir do mais recente')
  end
  object CheckListBox1: TCheckListBox
    Left = 24
    Top = 464
    Width = 673
    Height = 161
    Font.Charset = DEFAULT_CHARSET
    Font.Color = clWindowText
    Font.Height = -21
    Font.Name = 'MS Sans Serif'
    Font.Style = []
    ItemHeight = 25
    ParentFont = False
    TabOrder = 5
  end
  object ADOCommand1: TADOCommand
    Connection = FormMain.ADOConnection1
    Parameters = <>
    Left = 320
    Top = 8
  end
  object ADODataSet1: TADODataSet
    Parameters = <>
    Left = 352
    Top = 8
  end
  object RvProject1: TRvProject
    ProjectFile = 'C:\LIONS\Controle de Emprestimo 3\Relatorio1.rav'
    Left = 384
    Top = 8
  end
  object ADODataSet2: TADODataSet
    Connection = FormMain.ADOConnection1
    CommandText = 'SELECT * FROM Empresta'#13#10'ORDER BY Aparelho, Nome'
    Parameters = <>
    Left = 288
    Top = 8
  end
  object ADODataSet3: TADODataSet
    Connection = FormMain.ADOConnection1
    CommandText = 'SELECT * FROM Empresta'#13#10'ORDER BY Nome, Aparelho'
    Parameters = <>
    Left = 256
    Top = 8
  end
end
