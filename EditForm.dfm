object FormEdit: TFormEdit
  Left = 197
  Top = 210
  BorderIcons = [biSystemMenu, biMinimize]
  BorderStyle = bsSingle
  Caption = 'Alterara'#231#227'o e Remo'#231#227'o de Empr'#233'stimos'
  ClientHeight = 738
  ClientWidth = 664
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
    Left = 24
    Top = 48
    Width = 119
    Height = 25
    Caption = 'Empr'#233'stimos:'
    Font.Charset = DEFAULT_CHARSET
    Font.Color = clWindowText
    Font.Height = -21
    Font.Name = 'MS Sans Serif'
    Font.Style = []
    ParentFont = False
  end
  object Label2: TLabel
    Left = 32
    Top = 240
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
  object Label7: TLabel
    Left = 34
    Top = 648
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
  object Bevel1: TBevel
    Left = 16
    Top = 208
    Width = 641
    Height = 17
    Shape = bsBottomLine
  end
  object Label8: TLabel
    Left = 8
    Top = 8
    Width = 406
    Height = 24
    Caption = 'Alterara'#231#227'o e Remo'#231#227'o de Empr'#233'stimos'
    Font.Charset = ANSI_CHARSET
    Font.Color = clWindowText
    Font.Height = -21
    Font.Name = 'Arial Rounded MT Bold'
    Font.Style = [fsBold]
    ParentFont = False
  end
  object Bevel2: TBevel
    Left = 8
    Top = 16
    Width = 641
    Height = 25
    Shape = bsBottomLine
  end
  object ListBox1: TListBox
    Left = 24
    Top = 72
    Width = 625
    Height = 137
    Font.Charset = DEFAULT_CHARSET
    Font.Color = clWindowText
    Font.Height = -21
    Font.Name = 'MS Sans Serif'
    Font.Style = []
    ItemHeight = 25
    ParentFont = False
    TabOrder = 0
    OnClick = ListBox1Click
  end
  object ComboAparelho: TComboBox
    Left = 144
    Top = 232
    Width = 505
    Height = 33
    Font.Charset = DEFAULT_CHARSET
    Font.Color = clWindowText
    Font.Height = -21
    Font.Name = 'MS Sans Serif'
    Font.Style = []
    ItemHeight = 25
    MaxLength = 25
    ParentFont = False
    TabOrder = 1
    OnKeyPress = ComboAparelhoKeyPress
    OnSelect = ComboAparelhoSelect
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
  object EditData: TEdit
    Left = 208
    Top = 640
    Width = 185
    Height = 33
    Font.Charset = DEFAULT_CHARSET
    Font.Color = clWindowText
    Font.Height = -21
    Font.Name = 'MS Sans Serif'
    Font.Style = []
    MaxLength = 10
    ParentFont = False
    TabOrder = 4
    OnKeyPress = ComboAparelhoKeyPress
  end
  object Button1: TButton
    Left = 24
    Top = 688
    Width = 193
    Height = 33
    Caption = '&Gravar Altera'#231#245'es'
    Enabled = False
    Font.Charset = DEFAULT_CHARSET
    Font.Color = clWindowText
    Font.Height = -21
    Font.Name = 'MS Sans Serif'
    Font.Style = [fsBold]
    ParentFont = False
    TabOrder = 5
    OnClick = Button1Click
  end
  object Button2: TButton
    Left = 504
    Top = 688
    Width = 129
    Height = 33
    Caption = '&Sair'
    Font.Charset = DEFAULT_CHARSET
    Font.Color = clWindowText
    Font.Height = -21
    Font.Name = 'MS Sans Serif'
    Font.Style = [fsBold]
    ParentFont = False
    TabOrder = 7
    OnClick = Button2Click
  end
  object Button3: TButton
    Left = 248
    Top = 688
    Width = 209
    Height = 33
    Caption = '&Apagar Empr'#233'tismo'
    Font.Charset = DEFAULT_CHARSET
    Font.Color = clWindowText
    Font.Height = -21
    Font.Name = 'MS Sans Serif'
    Font.Style = [fsBold]
    ParentFont = False
    TabOrder = 6
    OnClick = Button3Click
  end
  object GroupBoxUsuario: TGroupBox
    Left = 24
    Top = 272
    Width = 617
    Height = 241
    Caption = 'Usu'#225'rio '
    Font.Charset = DEFAULT_CHARSET
    Font.Color = clWindowText
    Font.Height = -21
    Font.Name = 'MS Sans Serif'
    Font.Style = []
    ParentFont = False
    TabOrder = 2
    object Label9: TLabel
      Left = 13
      Top = 192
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
    object Label6: TLabel
      Left = 15
      Top = 152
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
    object Label5: TLabel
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
    object Label4: TLabel
      Left = 17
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
    object Label3: TLabel
      Left = 19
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
    object EditNome: TEdit
      Left = 120
      Top = 24
      Width = 481
      Height = 33
      Font.Charset = DEFAULT_CHARSET
      Font.Color = clWindowText
      Font.Height = -21
      Font.Name = 'MS Sans Serif'
      Font.Style = []
      MaxLength = 50
      ParentFont = False
      TabOrder = 0
      OnKeyPress = ComboAparelhoKeyPress
    end
    object EditEndereco: TEdit
      Left = 120
      Top = 64
      Width = 481
      Height = 33
      Font.Charset = DEFAULT_CHARSET
      Font.Color = clWindowText
      Font.Height = -21
      Font.Name = 'MS Sans Serif'
      Font.Style = []
      MaxLength = 40
      ParentFont = False
      TabOrder = 1
      OnKeyPress = ComboAparelhoKeyPress
    end
    object ComboCidade: TComboBox
      Left = 120
      Top = 104
      Width = 329
      Height = 33
      Font.Charset = DEFAULT_CHARSET
      Font.Color = clWindowText
      Font.Height = -21
      Font.Name = 'MS Sans Serif'
      Font.Style = []
      ItemHeight = 25
      MaxLength = 17
      ParentFont = False
      TabOrder = 2
      Text = 'Amparo-SP'
      OnKeyPress = ComboAparelhoKeyPress
      OnSelect = ComboAparelhoSelect
      Items.Strings = (
        'Amparo-SP'
        'Mt Alegre Sul -SP')
    end
    object EditRG: TEdit
      Left = 120
      Top = 144
      Width = 193
      Height = 33
      Font.Charset = DEFAULT_CHARSET
      Font.Color = clWindowText
      Font.Height = -21
      Font.Name = 'MS Sans Serif'
      Font.Style = []
      MaxLength = 20
      ParentFont = False
      TabOrder = 3
      OnKeyPress = ComboAparelhoKeyPress
    end
    object EditTelefone: TEdit
      Left = 120
      Top = 184
      Width = 193
      Height = 33
      Font.Charset = DEFAULT_CHARSET
      Font.Color = clWindowText
      Font.Height = -21
      Font.Name = 'MS Sans Serif'
      Font.Style = []
      MaxLength = 20
      ParentFont = False
      TabOrder = 4
      OnKeyPress = ComboAparelhoKeyPress
    end
  end
  object GroupBoxResponsavel: TGroupBox
    Left = 16
    Top = 520
    Width = 625
    Height = 105
    Caption = 'Respons'#225'vel '
    Font.Charset = DEFAULT_CHARSET
    Font.Color = clWindowText
    Font.Height = -21
    Font.Name = 'MS Sans Serif'
    Font.Style = []
    ParentFont = False
    TabOrder = 3
    object Label10: TLabel
      Left = 19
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
    object Label11: TLabel
      Left = 21
      Top = 68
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
    object EditNomeResp: TEdit
      Left = 128
      Top = 24
      Width = 481
      Height = 33
      Font.Charset = DEFAULT_CHARSET
      Font.Color = clWindowText
      Font.Height = -21
      Font.Name = 'MS Sans Serif'
      Font.Style = []
      MaxLength = 50
      ParentFont = False
      TabOrder = 0
      OnKeyPress = ComboAparelhoKeyPress
    end
    object EditTelefoneResp: TEdit
      Left = 128
      Top = 60
      Width = 217
      Height = 33
      Font.Charset = DEFAULT_CHARSET
      Font.Color = clWindowText
      Font.Height = -21
      Font.Name = 'MS Sans Serif'
      Font.Style = []
      MaxLength = 20
      ParentFont = False
      TabOrder = 1
      OnKeyPress = ComboAparelhoKeyPress
    end
  end
  object ADOCommand1: TADOCommand
    Connection = FormMain.ADOConnection1
    Parameters = <>
    Left = 544
    Top = 8
  end
  object ADODataSet1: TADODataSet
    Parameters = <>
    Left = 544
    Top = 40
  end
end
