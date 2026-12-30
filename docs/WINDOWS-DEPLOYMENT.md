# Implantação Windows, backup e rollback

## Construção do pacote

Gere o MSI num runner Windows com JDK 25 e WiX Toolset 3.14:

```powershell
.\gradlew.bat clean test packageWindows
```

O workflow [Windows package](../.github/workflows/windows-package.yml) executa os testes, cria o runtime com `jlink`, cria o MSI por usuário com `jpackage`, instala-o, atualiza-o para uma versão de teste, desinstala-o e publica `build/windows-installer/*.msi`. O ciclo automatizado usa apenas um MDB de bytes sintéticos e uma preferência de caminho descartável; ele confirma que o runtime incluído inicia, que a preferência sobrevive a upgrade/desinstalação e que o arquivo sintético permanece byte-a-byte inalterado. O instalador deve ser obtido do artefato do workflow da revisão aprovada; não use `build/windows-installer` de uma máquina de desenvolvimento como pacote aprovado sem repetir os testes.

O instalador contém apenas os JARs da aplicação e o runtime Java selecionado. Não empacota `Empr.mdb`, não cria um MDB e não define um caminho de banco. A pessoa operadora escolhe o banco existente no primeiro início. O caminho é mantido nas preferências do usuário do Windows, fora do diretório do aplicativo. O identificador de upgrade permanece estável entre versões do produto para que o MSI reconheça upgrades. Desinstalação não tem ação customizada para apagar essas preferências ou arquivos de dados.

## Piloto e corte

1. Identifique o MDB aprovado e registre seu caminho. Feche Java e Delphi antes de copiar ou gravar; somente um programa pode ser escritor.
2. Faça um backup em mídia/localização separada e verifique seu SHA-256:

   ```powershell
   .\scripts\windows\Invoke-MdbSafety.ps1 `
     -Action Backup `
     -DatabasePath 'D:\dados\Empr.mdb' `
     -BackupDirectory 'E:\backup-controle'
   ```

   O script cria um nome de backup único, verifica o SHA-256 da cópia e retorna caminho/hash sem ler nem imprimir registros. Use o caminho retornado para conferir que o backup está na mídia esperada. O backup deve ser legível e sua restauração deve ser ensaiada primeiro numa cópia sintética ou descartável, nunca no MDB oficial.
3. Faça primeiro o aceite funcional em uma cópia controlada do MDB e com dados sintéticos. Confira cadastro, consulta, alteração, remoção, estatísticas, seleção e ordenação de relatório, visualização, PDF e impressão. Não salve saída com dados pessoais fora do local aprovado.
4. Instale por usuário e selecione explicitamente a cópia de teste. Verifique a inicialização em uma conta sem Java global e confirme que o caminho selecionado persiste após fechar e reabrir a aplicação.
5. Antes do corte, repita e confira o backup verificável do MDB oficial. Mantenha Delphi disponível, mas fechado. Durante o piloto e a operação normal, não permita escrita simultânea pelos dois programas.
6. Valide o esquema e a integridade do MDB após a aceitação e antes de autorizar o corte. O script de cópia verifica bytes por hash, não substitui uma validação Access do esquema.

## Atualização e desinstalação

Teste instalação, upgrade e desinstalação em uma conta e MDB sintéticos. Confirme que:

- o MSI executa por usuário sem elevação;
- a atualização substitui a versão instalada e mantém o atalho/menu;
- o MDB permanece no caminho original e byte-a-byte inalterado pela instalação;
- o caminho de MDB salvo nas preferências do usuário permanece disponível após upgrade e desinstalação;
- reinstalar não seleciona/cria automaticamente outro banco.

Uma desinstalação seguida de reinstalação não deve ser usada como método para limpar configuração. Não remova manualmente preferências do usuário como parte de uma atualização. Se houver divergência, pare o rollout e preserve cópia do banco e do caminho configurado.

## Rollback ao Delphi

Se o Java falhar, feche-o antes de fazer qualquer restauração. Não abra Delphi enquanto Java estiver ativo. Caso o MDB precise voltar a um estado anterior, confira visualmente o arquivo de backup e seu hash, faça uma cópia de segurança adicional e use o caminho exato:

```powershell
.\scripts\windows\Invoke-MdbSafety.ps1 `
  -Action Restore `
  -DatabasePath 'D:\dados\Empr.mdb' `
  -BackupPath 'E:\backup-controle\Empr-backup-<data>-<id>.mdb' `
  -BackupDirectory 'E:\backup-controle' `
  -ConfirmRestore
```

`-ConfirmRestore` é obrigatório; a restauração também aceita `-WhatIf` para conferir a ação sem alterar o destino. Antes da substituição, o script guarda o MDB atual em um backup `Empr-pre-restore-*`, prepara a cópia verificada no mesmo volume e usa substituição de arquivo, verificando o hash final. Não apague esses arquivos de segurança até concluir a revalidação.

Antes de voltar a gravar pelo Delphi, valide o banco restaurado no Access e confira tabela, campos, registros e integridade contra o backup/estado aprovado. Se Java já gravou dados depois do backup, restaurar o backup antigo descartará essas gravações: preserve uma cópia do estado atual e obtenha aprovação operacional antes de prosseguir. A disponibilidade do Delphi não é autorização para escritores concorrentes.

Os testes `scripts/windows/Test-WindowsInstaller.ps1` e `scripts/windows/Test-MdbSafety.ps1` criam somente dados sintéticos sob `build/` e cobrem ciclo de vida do MSI, cópia com hash, confirmação explícita, cópia pré-restauração e `-WhatIf`. O workflow Windows executa esses testes. Eles não substituem o aceite manual em uma cópia real aprovada do MDB, impressão física, validação do esquema Access nem piloto operacional. Não use esses scripts nem qualquer teste automatizado diretamente contra o MDB oficial.
