# Bitora - Aplicação de Trading de Criptomoedas

Aplicação Android desenvolvida em Kotlin para simulação de compra e venda de criptomoedas.

## Descrição

Bitora é uma aplicação móvel que permite aos utilizadores simular operações de trading de criptomoedas. A aplicação utiliza preços reais obtidos através da API CoinGecko e permite operações com as 5 principais criptomoedas do mercado.

## Funcionalidades

- **Autenticação**: Registo e login com email/password via Firebase Authentication
- **Dashboard**: Visualização do saldo em EUR e valor total da carteira
- **Mercado**: Consulta de preços em tempo real das criptomoedas
- **Compra/Venda**: Operações de compra e venda de criptomoedas
- **Depósito**: Adição de saldo através de cartão fictício
- **Histórico**: Consulta de todas as transações realizadas

## Criptomoedas Suportadas

| Moeda | Símbolo |
|-------|---------|
| Bitcoin | BTC |
| Ethereum | ETH |
| Tether | USDT |
| BNB | BNB |
| XRP | XRP |

## Arquitetura

O projeto segue os princípios de **Clean Architecture** com o padrão **MVVM** (Model-View-ViewModel):

```
app/src/main/java/com/example/bitora/
├── data/
│   ├── api/              # Chamadas à API externa
│   ├── model/            # Modelos de dados
│   └── repository/       # Repositórios de dados
├── domain/
│   └── model/            # Modelos de domínio
├── presentation/
│   ├── auth/             # Ecrãs de autenticação
│   ├── home/             # Dashboard principal
│   ├── market/           # Mercado de criptomoedas
│   ├── deposit/          # Depósito de saldo
│   ├── history/          # Histórico de transações
│   └── navigation/       # Navegação da aplicação
└── ui/theme/             # Tema e estilos
```

## Tecnologias Utilizadas

| Tecnologia | Utilização |
|------------|------------|
| **Kotlin** | Linguagem de programação |
| **Jetpack Compose** | Interface gráfica declarativa |
| **Firebase Authentication** | Autenticação de utilizadores |
| **Cloud Firestore** | Base de dados na cloud |
| **OkHttp3** | Cliente HTTP para chamadas à API |
| **Gson** | Serialização/deserialização JSON |
| **Navigation Compose** | Navegação entre ecrãs |
| **Material 3** | Design system |

## API Externa

A aplicação utiliza a [API CoinGecko](https://www.coingecko.com/en/api) (gratuita) para obter os preços das criptomoedas em tempo real.

**Endpoint utilizado:**
```
GET https://api.coingecko.com/api/v3/simple/price?ids=bitcoin,ethereum,tether,binancecoin,ripple&vs_currencies=eur
```

## Estrutura da Base de Dados (Firestore)

```
users/{userId}/
├── email: String
├── balance: Double (saldo em EUR)
├── wallet: Map (quantidade de cada criptomoeda)
├── fcmToken: String (token para notificações)
├── createdAt: Timestamp
└── transactions/ (subcoleção)
    └── {transactionId}/
        ├── type: String ("DEPOSIT", "BUY", "SELL")
        ├── crypto: String (id da criptomoeda)
        ├── amount: Double (quantidade)
        ├── eurValue: Double (valor em EUR)
        └── timestamp: Timestamp
```

## Configuração do Projeto

### Pré-requisitos

- Android Studio Hedgehog ou superior
- JDK 11 ou superior
- Conta Firebase

### Configuração Firebase

1. Criar um projeto no [Firebase Console](https://console.firebase.google.com/)
2. Adicionar uma aplicação Android com o package name: `com.example.bitora`
3. Fazer download do ficheiro `google-services.json`
4. Colocar o ficheiro na pasta `app/`
5. Ativar os serviços:
   - **Authentication** → Email/Password
   - **Cloud Firestore** → Criar base de dados

### Compilação

```bash
# Clonar o repositório
git clone https://github.com/MachadaoIT/bitora.git

# Abrir no Android Studio e sincronizar o Gradle

# Compilar o projeto
./gradlew assembleDebug
```

## Requisitos do Sistema

- **minSdk**: 26 (Android 8.0)
- **targetSdk**: 36
- **compileSdk**: 36

## Autor

Desenvolvido como projeto académico.

## Licença

Este projeto é apenas para fins educacionais.

