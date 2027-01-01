# Relatórios JasperReports

## Fluxo

O relatório é gerado a partir da tabela existente `Empresta`; não altera o esquema nem escreve no MDB. A pessoa operadora pode marcar empréstimos, escolher a ordenação por nome, aparelho, data mais antiga ou mais recente e informar o texto de local/data. Sem linhas marcadas, o relatório inclui todos os registros.

`src/main/resources/reports/loan-report.jrxml` é o modelo editável em Jaspersoft Studio Community. O relatório usa páginas A4 em retrato e blocos compactos por empréstimo, com uma linha para aparelho/data, Beneficiário/RG, endereço, cidade/telefone do Beneficiário e Responsável/telefone. O cabeçalho e o logo repetem-se nas páginas; textos longos podem aumentar a altura do bloco para evitar truncamento. Com dados típicos, a paginação comporta aproximadamente 10–14 empréstimos por página. `ReportPreviewDialog` oferece pré-visualização, impressão e um diálogo **Salvar PDF como…**; o aplicativo não cria nem compartilha PDFs automaticamente.

O logo estático da imagem de relatório `QRImage1` foi extraído de `VisRelatorio.dfm` para `src/main/resources/reports/lions-logo.png`. O componente Delphi é uma `TQRImage` fixa, sem vínculo com campo do MDB; o único payload gráfico encontrado era um bitmap de 272 × 240, sem metadados textuais. A imagem é passada ao JasperReports como recurso de classe, e os testes sintéticos confirmam sua presença em todas as páginas do PDF.

Os testes de relatório usam somente linhas sintéticas. Para validar impressão e o fluxo completo de uma instalação, use uma cópia controlada do MDB em Windows; não use dados reais em fixtures, logs ou documentação.

## Versões e licenças consultadas

| Componente | Versão fixada | Licença publicada | Referência consultada |
|---|---:|---|---|
| JasperReports Library | 6.21.3 | GNU LGPL v3 | [POM no Maven Central](https://repo.maven.apache.org/maven2/net/sf/jasperreports/jasperreports/6.21.3/jasperreports-6.21.3.pom) e [licença do projeto](https://jasperreports.sourceforge.net/license.html) |
| OpenPDF (exportação PDF) | 1.3.39 | GNU LGPL v2.1 ou Mozilla Public License 2.0 | [POM pai no Maven Central](https://repo.maven.apache.org/maven2/com/github/librepdf/openpdf-parent/1.3.39/openpdf-parent-1.3.39.pom) |
| Jaspersoft Studio Community | Não incluído no aplicativo | Verificar a licença da versão de Studio escolhida | [Edição Community](https://www.jaspersoft.com/products/jaspersoft-community) |

O JasperReports declara LGPL v3 no POM e publica o texto da LGPL versão 3. OpenPDF declara LGPL v2.1 ou MPL 2.0. O Studio é ferramenta de autoria; não é dependência runtime nem está empacotado. Antes de distribuir o aplicativo, conferir avisos/licenças de todas as dependências runtime transitivas e cumprir os avisos e obrigações das licenças selecionadas. Esta verificação dos componentes de relatório não substitui uma revisão completa do pacote de distribuição.

## Verificação local

```sh
./gradlew test -x prepareMdbCopy --tests 'dpanhan.desktop.report.*'
```

Esse comando executa os testes sintéticos sem exigir um MDB real. Os testes de prova do UCanAccess continuam dependendo de uma cópia descartável do banco, conforme [docs/UCANACCESS-PROOF.md](UCANACCESS-PROOF.md).
