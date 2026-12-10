# Fluxo Finance

Aplicativo Android para registrar gastos, acompanhar parcelas e organizar o orçamento. Os dados ficam no dispositivo.

## Como usar

- Em **Lançar**, informe descrição, valor total, data e categoria. Escolha **À vista** ou **A prazo**.
- Para compras a prazo, informe a quantidade de parcelas e escolha o primeiro vencimento no calendário. Escolha se há juros. Para compras com juros, informe o preço sem juros e a taxa total de juros em porcentagem (por exemplo, 10% sobre R$ 100 resulta em R$ 110). O app divide a soma entre as parcelas. A última recebe os centavos restantes. No simulador, a taxa é mensal e os juros são compostos.
- Em **Gastos**, abra as parcelas de uma compra para conferir os vencimentos e registrar pagamentos. Com os lembretes ativados, o app avisa quando faltam até três dias para uma parcela em aberto vencer.
- Em **Gastos**, selecione o período para consultar lançamentos e o gráfico por categoria. Em **Resumo**, acompanhe o saldo, veja os alertas e abra o simulador de juros.

O Resumo considera o mês de calendário até hoje. O total lançado usa a data da compra. O saldo mensal desconta compras à vista do mês e parcelas pela data do pagamento, inclusive de compras anteriores. O limite definido se aplica a cada mês. Os atalhos mostram até três categorias do mês, por quantidade de compras, com desempate alfabético.

## Notificações locais

- Em **Resumo**, toque em **Permitir alertas** e habilite as notificações do Android, incluindo o canal Lembretes acolhedores.
- **Gastos recorrentes:** três ou mais compras na mesma categoria nos últimos sete dias de calendário, incluindo hoje. Datas futuras não contam. Uma compra parcelada conta apenas uma vez. Cada categoria dispara um novo alerta somente ao atingir o limiar depois de estar abaixo dele.
- **Parcelas:** um lembrete por parcela não paga cujo vencimento esteja entre hoje e três dias à frente. Parcelas pagas ou excluídas têm os lembretes cancelados.
- A verificação acontece ao abrir o aplicativo, ao alterar gastos e periodicamente em segundo plano via WorkManager (intervalo mínimo de 15 minutos; o Android pode adiar a execução). Não é necessário servidor de push ou internet.

## Glossário

| Termo | Como funciona no aplicativo |
| --- | --- |
| Gasto à vista | Reduz o saldo disponível no lançamento. |
| Gasto a prazo | Compra com uma ou mais parcelas. Cada pagamento reduz o saldo pelo valor da parcela. |
| Vencimento | Dia previsto para pagar a parcela. Se o mês for mais curto, vale seu último dia. |
| Pago | Gasto à vista registrado ou compra a prazo com todas as parcelas pagas. |
| Limite | Valor definido pelo usuário para acompanhar os gastos. |
| Saldo disponível | Limite menos os gastos à vista e as parcelas já pagas. |

## Tecnologias

Kotlin, Android, Jetpack Compose, Room, WorkManager e Gradle Kotlin DSL.

## Estrutura do projeto

A organização do módulo Android segue o [AulaPRMO](https://github.com/tarsisms/AulaPRMO).

- `app/src/main/java/br/edu/ifal/financeproject/` contém a atividade principal e o verificador periódico de alertas.
- No pacote do aplicativo, `ui/telas/` contém as quatro abas, `ui/dialogos/` os diálogos e `ui/componentes/` os controles reutilizáveis, incluindo `ui/componentes/campos/` para os campos de formulário.
- `dados/banco/` contém o banco Room, `dados/preferencias/` as preferências, `dados/dao/` os DAOs e `dados/modelo/` as entidades.
- `financas/` reúne as regras de análise e a formatação. `notificacoes/` contém o envio de lembretes.
- `app/src/main/java/br/edu/ifal/financeproject/ui/theme/` contém cores, tipografia e tema.
- `app/src/main/res/` reúne os recursos do aplicativo.
- `app/src/test/` e `app/src/androidTest/` contêm os testes locais e instrumentados.
- `gradle/` contém a configuração e o wrapper do Gradle.
- `apresentacao/` reúne o material de apresentação e a imagem da marca.

## Executar localmente

1. Clone o repositório e abra a pasta no Android Studio.
2. Aguarde a sincronização do Gradle.
3. Execute o módulo `app` em um emulador ou dispositivo Android 7.0 (API 24) ou superior. O projeto compila com a API 35.

O esquema do banco Room está na versão 11. A migração 10 → 11 acrescenta índices de data e preserva os registros. A migração da versão 8 preserva os gastos e as parcelas e inicializa os juros em zero. A atualização recria o banco de exemplos das versões anteriores à 8, conforme o item #19.
