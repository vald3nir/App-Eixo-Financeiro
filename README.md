# Eixo Financeiro

Registro e acompanhamento mensal de gastos e receitas pessoais.

**Stack:** Kotlin, Jetpack Compose (Material 3), Room, Dagger 2 (KSP), WorkManager, MVVM.
minSdk 26, targetSdk 36.

## Como rodar
1. Abra a pasta no Android Studio (JDK 17 ou superior) e aguarde o Gradle Sync.
2. Execute o módulo `app`.
3. Testes das regras de negócio: `./gradlew testDebugUnitTest`

## Estrutura (`app/src/main/java/br/com/controlefinanceiro`)
| Pacote | Conteúdo |
|---|---|
| `domain` | Modelos e regras em Kotlin puro: recorrência, relatório, vencimentos, valores |
| `data` | Entidades, DAOs, banco Room e repositório |
| `di` | Componente e módulos Dagger |
| `notification` | Worker e notificação de vencimento |
| `ui` | Telas Compose e ViewModels |

## Regras adotadas
- Valores são armazenados em centavos (`Long`).
- Conta fixa repete todo mês a partir do primeiro vencimento; dia 29–31 cai no último dia dos meses curtos.
- Conta avulsa entra no relatório no mês do vencimento, paga ou não.
- "Saldo previsto" considera todas as receitas e gastos cadastrados no mês.
- Remover uma conta fixa encerra a partir do mês exibido e preserva os anteriores.

## Notificações
O WorkManager verifica a cada 3 horas, e também ao abrir o app e ao cadastrar uma conta.
Avisa entre 8h e 21h59, na véspera (ou no próprio dia, se o aviso da véspera não saiu),
uma única vez por vencimento e só para contas em aberto. O horário não é exato: o Android
pode adiar tarefas para economizar bateria, e alguns fabricantes restringem apps em segundo plano.
