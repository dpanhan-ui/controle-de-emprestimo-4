# Configuração e execução

## Aplicação Java desktop

A fundação Java usa Java 25 e o Gradle Wrapper incluído. Em um ambiente com JDK 25:

```sh
./gradlew run
```

Na primeira execução, selecione um arquivo `.mdb` existente. O caminho validado é salvo nas preferências do usuário do sistema operacional. A aplicação confirma que o arquivo pode ser aberto e contém `Empresta` e os campos observados em [DATA.md](DATA.md); arquivos ausentes, ilegíveis ou incompatíveis geram uma mensagem explícita. Nenhum banco vazio é criado como alternativa. A validação é executada fora da thread de eventos Swing.

### Instalador Windows

Em Windows com JDK 25 e WiX Toolset 3.14, gere o instalador por usuário com:

```powershell
.\gradlew.bat clean test packageWindows
```

O task `packageWindows` cria um runtime reduzido com `jlink` e o inclui no MSI via `jpackage`. O pacote e o runtime ficam em `build/windows-installer` e `build/windows-runtime`. O instalador oferece menu Iniciar e atalho; Java pré-instalado e privilégios de administrador não são requisitos. A integração contínua executa esse caminho em `windows-2022` e publica o MSI como artefato de workflow.

Esse pacote instala somente a aplicação e o runtime. Ele não inclui nem procura `Empr.mdb`; selecione o MDB existente na primeira execução. As preferências de caminho ficam no armazenamento de preferências do usuário, fora da pasta de instalação. Atualizar ou desinstalar remove componentes da aplicação, não o MDB nem as preferências. Siga [WINDOWS-DEPLOYMENT.md](WINDOWS-DEPLOYMENT.md) para piloto, backup e rollback.

Os testes da aplicação podem ser executados sem acessar o MDB local:

```sh
./gradlew test -x prepareMdbCopy --tests 'dpanhan.desktop.**'
```

`./gradlew test` inclui também a prova UCanAccess da issue #3, que prepara uma cópia descartável do MDB local. Execute essa prova somente quando isso for apropriado para seu ambiente e usando o fluxo documentado em [UCANACCESS-PROOF.md](UCANACCESS-PROOF.md).

O instalador Windows deve ser construído em Windows; `jpackage` não produz um instalador Windows a partir deste ambiente Linux. Nenhuma execução de instalador nativo é afirmada fora do workflow Windows.

## Aplicação Delphi legada

## Ambiente suportado

O projeto foi produzido para Delphi 7 em Windows. Os sinais registrados são:

- `LionsEmpr.dof` com `Version=7.0`.
- Dependência de `Windows`, `ADODB` e componentes VCL.
- Provider Jet OLEDB 4.0.

## Abrir o projeto

1. Instale Delphi 7 ou uma versão compatível em Windows.
2. Confirme que QuickReport e os componentes Rave referenciados estão disponíveis.
3. Abra `LionsEmpr.dpr`.
4. Confirme que `Empr.mdb` está em um diretório acessível ao arquivo executável ou ao diretório de execução.
5. Compile o projeto.

A configuração do projeto está em `LionsEmpr.dof` e `LionsEmpr.cfg`.

## Banco

Antes da primeira execução:

1. Faça uma cópia de segurança do `Empr.mdb`.
2. Confirme que o arquivo contém a tabela `Empresta`.
3. Confirme que os campos descritos em [DATA.md](DATA.md) existem.
4. Teste a conexão por `MainForm.ADOConnection1`.

O repositório não contém esquema SQL para criar ou recriar o banco.

## Executar

Em Windows, a opção mais simples é executar `LionsEmpr.exe` existente no repositório local, ou compilar `LionsEmpr.dpr` e executar o executável gerado.

O executável não deve ser versionado. `.gitignore` já exclui `*.exe`.

## Compilar

Não existe script `.bat`, Makefile ou CI. O caminho padrão é compilar pelo IDE Delphi.

Ao compilar, os artefatos esperados incluem:

- Arquivos `.dcu`.
- Arquivo `.ddp`, se usado pelo IDE.
- Executável `LionsEmpr.exe`.

Esses arquivos estão excluídos pelo `.gitignore`.

## Checklist manual

- A aplicação abre na janela principal.
- A conexão ao banco funciona.
- Um cadastro é gravado em `Empresta`.
- O cadastro aparece na tela de alteração.
- A alteração persiste.
- A remoção atualiza a lista.
- O resumo por aparelho e o total estão corretos.
- O relatório permite filtro e ordenação.
- A impressão ou visualização abre.
