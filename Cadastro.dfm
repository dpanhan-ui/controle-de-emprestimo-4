object FormCadastro: TFormCadastro
  Left = 195
  Top = 117
  BorderIcons = [biSystemMenu, biMinimize]
  BorderStyle = bsSingle
  Caption = 'Cadastro de Aparelhos'
  ClientHeight = 575
  ClientWidth = 631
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
  object LbAparelho: TLabel
    Left = 24
    Top = 56
    Width = 85
    Height = 25
    Caption = 'Aparelho:'
    Font.Charset = DEFAULT_CHARSET
    Font.Color = clWindowText
    Font.Height = -21
    Font.Name = 'MS Sans Serif'
    Font.Style = []
    ParentFont = False
  end
  object LbDataEmprestimo: TLabel
    Left = 18
    Top = 480
    Width = 155
    Height = 25
    Caption = 'Data Empr'#233'stimo:'
    Font.Charset = DEFAULT_CHARSET
    Font.Color = clWindowText
    Font.Height = -21
    Font.Name = 'MS Sans Serif'
    Font.Style = []
    ParentFont = False
  end
  object Label7: TLabel
    Left = 8
    Top = 8
    Width = 232
    Height = 24
    Caption = 'Cadastro de Aparelhos'
    Font.Charset = ANSI_CHARSET
    Font.Color = clWindowText
    Font.Height = -21
    Font.Name = 'Arial Rounded MT Bold'
    Font.Style = [fsBold]
    ParentFont = False
  end
  object Bevel1: TBevel
    Left = 8
    Top = 8
    Width = 609
    Height = 25
    Shape = bsBottomLine
  end
  object ComboAparelho: TComboBox
    Left = 128
    Top = 56
    Width = 473
    Height = 33
    Font.Charset = DEFAULT_CHARSET
    Font.Color = clWindowText
    Font.Height = -21
    Font.Name = 'MS Sans Serif'
    Font.Style = []
    ItemHeight = 25
    MaxLength = 25
    ParentFont = False
    TabOrder = 0
    Items.Strings = (
      'cadeira de rodas'
      'par de muletas'
      'colch'#227'o d'#39#225'gua'
      'colch'#227'o casca de ovo'
      'andador'
      'bengala canadense'
      'cadeira p/ banho'
      'cama hospitalar')
  end
  object BtGravar: TButton
    Left = 56
    Top = 520
    Width = 145
    Height = 33
    Caption = '&Gravar Dados'
    Font.Charset = DEFAULT_CHARSET
    Font.Color = clWindowText
    Font.Height = -21
    Font.Name = 'MS Sans Serif'
    Font.Style = [fsBold]
    ParentFont = False
    TabOrder = 4
    OnClick = BtGravarClick
  end
  object BtSair: TButton
    Left = 440
    Top = 520
    Width = 121
    Height = 33
    Caption = '&Sair'
    Font.Charset = DEFAULT_CHARSET
    Font.Color = clWindowText
    Font.Height = -21
    Font.Name = 'MS Sans Serif'
    Font.Style = [fsBold]
    ParentFont = False
    TabOrder = 6
    OnClick = BtSairClick
  end
  object EditData: TEdit
    Left = 184
    Top = 472
    Width = 233
    Height = 33
    Font.Charset = DEFAULT_CHARSET
    Font.Color = clWindowText
    Font.Height = -21
    Font.Name = 'MS Sans Serif'
    Font.Style = []
    MaxLength = 10
    ParentFont = False
    TabOrder = 3
  end
  object BtLimpar: TButton
    Left = 240
    Top = 520
    Width = 161
    Height = 33
    Caption = '&Limpar Campos'
    Font.Charset = DEFAULT_CHARSET
    Font.Color = clWindowText
    Font.Height = -21
    Font.Name = 'MS Sans Serif'
    Font.Style = [fsBold]
    ParentFont = False
    TabOrder = 5
    OnClick = BtLimparClick
  end
  object GroupBoxUsuario: TGroupBox
    Left = 16
    Top = 104
    Width = 585
    Height = 185
    Caption = 'Usu'#225'rio '
    Font.Charset = DEFAULT_CHARSET
    Font.Color = clWindowText
    Font.Height = -21
    Font.Name = 'MS Sans Serif'
    Font.Style = []
    ParentFont = False
    TabOrder = 1
    object LbNome: TLabel
      Left = 11
      Top = 32
      Width = 63
      Height = 25
      Caption = 'Nome: '
      Font.Charset = DEFAULT_CHARSET
      Font.Color = clWindowText
      Font.Height = -21
      Font.Name = 'MS Sans Serif'
      Font.Style = []
      ParentFont = False
    end
    object LbEndereco: TLabel
      Left = 9
      Top = 72
      Width = 95
      Height = 25
      Caption = 'Endere'#231'o: '
      Font.Charset = DEFAULT_CHARSET
      Font.Color = clWindowText
      Font.Height = -21
      Font.Name = 'MS Sans Serif'
      Font.Style = []
      ParentFont = False
    end
    object LbCidade: TLabel
      Left = 14
      Top = 112
      Width = 74
      Height = 25
      Caption = 'Cidade: '
      Font.Charset = DEFAULT_CHARSET
      Font.Color = clWindowText
      Font.Height = -21
      Font.Name = 'MS Sans Serif'
      Font.Style = []
      ParentFont = False
    end
    object LbTelefone: TLabel
      Left = 13
      Top = 152
      Width = 88
      Height = 25
      Caption = 'Telefone: '
      Font.Charset = DEFAULT_CHARSET
      Font.Color = clWindowText
      Font.Height = -21
      Font.Name = 'MS Sans Serif'
      Font.Style = []
      ParentFont = False
    end
    object EditNome: TEdit
      Left = 112
      Top = 24
      Width = 449
      Height = 33
      MaxLength = 50
      TabOrder = 0
    end
    object EditEndereco: TEdit
      Left = 112
      Top = 64
      Width = 449
      Height = 33
      MaxLength = 40
      TabOrder = 1
    end
    object ComboCidade: TComboBox
      Left = 112
      Top = 104
      Width = 329
      Height = 33
      ItemHeight = 25
      MaxLength = 17
      TabOrder = 2
      Text = 'Amparo-SP'
      Items.Strings = (
        'Amparo-SP'
        'Mt Alegre Sul -SP')
    end
    object EditTelefone: TEdit
      Left = 112
      Top = 144
      Width = 257
      Height = 33
      MaxLength = 20
      TabOrder = 3
    end
  end
  object GroupBoxResponsavel: TGroupBox
    Left = 16
    Top = 304
    Width = 585
    Height = 153
    Caption = 'Respons'#225'vel '
    Font.Charset = DEFAULT_CHARSET
    Font.Color = clWindowText
    Font.Height = -21
    Font.Name = 'MS Sans Serif'
    Font.Style = []
    ParentFont = False
    TabOrder = 2
    object LbNomeResp: TLabel
      Left = 11
      Top = 32
      Width = 63
      Height = 25
      Caption = 'Nome: '
      Font.Charset = DEFAULT_CHARSET
      Font.Color = clWindowText
      Font.Height = -21
      Font.Name = 'MS Sans Serif'
      Font.Style = []
      ParentFont = False
    end
    object LbEnderecoResp: TLabel
      Left = 13
      Top = 116
      Width = 88
      Height = 25
      Caption = 'Telefone: '
      Font.Charset = DEFAULT_CHARSET
      Font.Color = clWindowText
      Font.Height = -21
      Font.Name = 'MS Sans Serif'
      Font.Style = []
      ParentFont = False
    end
    object SpeedButton1: TSpeedButton
      Left = 544
      Top = 32
      Width = 23
      Height = 22
      Glyph.Data = {
        76010000424D7601000000000000760000002800000020000000100000000100
        04000000000000010000120B0000120B00001000000000000000000000000000
        800000800000008080008000000080008000808000007F7F7F00BFBFBF000000
        FF0000FF000000FFFF00FF000000FF00FF00FFFF0000FFFFFF00333333333333
        33333333333333333333333333333333333333FF333333333333300333333333
        33333773FF33333333333090033333333333373773FF33333333330990033333
        3333337F3773FF33333333099990033333333373F33773FFF333333099999007
        33333337F33337773333333099999903333333373F3333733333333309999033
        333333337F3337F333333333099990733333333373F3F77F3333333330900907
        3333333337F77F77F33333333003709073333333377377F77F33333337333709
        073333333733377F77F33333333333709033333333333377F7F3333333333337
        0733333333333337773333333333333333333333333333333333}
      NumGlyphs = 2
      OnClick = SpeedButton1Click
    end
    object LbRG: TLabel
      Left = 15
      Top = 76
      Width = 39
      Height = 25
      Caption = 'RG: '
      Font.Charset = DEFAULT_CHARSET
      Font.Color = clWindowText
      Font.Height = -21
      Font.Name = 'MS Sans Serif'
      Font.Style = []
      ParentFont = False
    end
    object EditNomeResp: TEdit
      Left = 112
      Top = 32
      Width = 425
      Height = 33
      MaxLength = 50
      TabOrder = 0
    end
    object EditTelefoneResp: TEdit
      Left = 112
      Top = 108
      Width = 257
      Height = 33
      MaxLength = 20
      TabOrder = 1
    end
    object EditRG: TEdit
      Left = 112
      Top = 68
      Width = 257
      Height = 33
      MaxLength = 20
      TabOrder = 2
    end
  end
  object ADOCommand1: TADOCommand
    Connection = FormMain.ADOConnection1
    Parameters = <>
    Left = 376
    Top = 8
  end
end
