# Jogo da Memória Distribuído — Java RMI

Projeto acadêmico da disciplina de Sistemas Distribuídos — Engenharia de Computação, UFCI, 2026.

O sistema implementa um jogo da memória competitivo para dois jogadores, executado em processos Java independentes. O servidor mantém o estado oficial da partida e os clientes apresentam uma interface desktop em Java Swing. A comunicação bidirecional utiliza **Java Remote Method Invocation (RMI)**, incluindo callbacks para atualizar o adversário sem que ele precise solicitar cada atualização.

## Sumário

- [Objetivos e regras](#objetivos-e-regras)
- [Arquitetura](#arquitetura)
- [Organização dos projetos](#organização-dos-projetos)
- [Fundamentos de Java RMI](#fundamentos-de-java-rmi)
- [Contratos remotos](#contratos-remotos)
- [Estado e regras no servidor](#estado-e-regras-no-servidor)
- [Fluxos distribuídos](#fluxos-distribuídos)
- [Interface gráfica](#interface-gráfica)
- [Compilação e execução](#compilação-e-execução)
- [Testes](#testes)
- [Limitações e melhorias](#limitações-e-melhorias)

## Objetivos e regras

- Dois jogadores participam da mesma partida, inclusive em computadores distintos.
- O servidor gera uma matriz 4 × 4 embaralhada, contendo 16 cartas e oito pares.
- O primeiro cliente admitido é `JOGADOR_1`; o segundo é `JOGADOR_2`. Um terceiro cliente é recusado.
- A partida começa quando ambos estão conectados. O jogador 1 inicia.
- Somente o jogador da vez pode selecionar cartas. Ambos visualizam as revelações.
- Um par correto permanece descoberto e o jogador mantém a vez.
- Um par incorreto permanece visível por aproximadamente dois segundos; depois é ocultado e a vez passa ao adversário.
- Cada tentativa de formar um par contabiliza um acerto ou erro. O total de jogadas é a soma dos dois.
- Ao descobrir todos os pares, vence quem tiver mais acertos; pontuações iguais resultam em empate.
- O resultado é apresentado aos dois jogadores. Cada cliente encerra sua aplicação ao fechar a caixa de resultado.
- O servidor reinicia o estado após o fim normal ou a desconexão de um participante, permitindo novas partidas.

> **Escopo desta documentação:** baseada no código apresentado e nas alterações desenvolvidas durante a evolução do projeto (incluindo UUID, heartbeat e portas fixas). O repositório final não foi disponibilizado para inspeção ou compilação; confira as assinaturas e configurações com a versão efetivamente entregue. A interface apresentada usa números; a associação de pares a imagens, prevista no enunciado, deve ser confirmada na implementação final.

## Arquitetura

O projeto segue uma arquitetura cliente-servidor com estado centralizado. Não há comunicação direta entre os clientes. O servidor exerce o papel de middleware: recebe solicitações, valida regras, modifica o estado e distribui atualizações.

```mermaid
flowchart TB
    C[Common-Jogo_Memoria\nContratos e modelos compartilhados]
    S[Server-Jogo_Memoria\nEstado oficial e regras]
    J1[Client-Jogo_Memoria\nJogador 1 / Swing]
    J2[Client-Jogo_Memoria\nJogador 2 / Swing]
    C -. dependência Maven .-> S
    C -. dependência Maven .-> J1
    C -. dependência Maven .-> J2
    J1 -->|Chamadas RMI| S
    J2 -->|Chamadas RMI| S
    S -->|Callbacks RMI| J1
    S -->|Callbacks RMI| J2
```

| Componente | Responsabilidade |
|---|---|
| Common | Define contratos remotos, DTO, enums, modelos e configuração compartilhada. Não é um serviço de rede independente. |
| Server | Mantém tabuleiro, jogadores, sessões, pontuação, turnos e monitoramento de conexão. |
| Client | Conecta ao servidor, exporta callback, apresenta o tabuleiro e envia ações do usuário. |

### Tecnologias

Java 21, Java RMI/JRMP sobre TCP, Java Swing, Maven, Maven Shade Plugin e NetBeans (ambiente de desenvolvimento). Não há necessidade de banco de dados: o estado é mantido em memória.

## Organização dos projetos

```text
sd-jogo-memoria/
├── Common-Jogo_Memoria/
│   ├── pom.xml
│   └── src/main/java/com/sd/common/jogo_memoria/
│       ├── Application.java
│       ├── dtos/ResponseDto.java
│       ├── Enums/
│       │   ├── EnumIdentificaJogador.java
│       │   └── EnumResultadoJogada.java
│       ├── Interfaces/
│       │   ├── PartidaInterface.java
│       │   └── ClienteCallbackInterface.java
│       ├── Models/
│       │   ├── Carta.java
│       │   ├── Jogador.java
│       │   └── Tabuleiro.java
│       └── Utils/Configuracao.java
├── Server-Jogo_Memoria/
│   ├── pom.xml
│   └── src/main/java/com/sd/server/jogo_memoria/
│       ├── Application.java
│       ├── Controllers/PartidaController.java
│       ├── Services/
│       │   ├── ServiceCarta.java
│       │   └── ServiceTabuleiro.java
│       └── Utils/Partida.java
└── Client-Jogo_Memoria/
    ├── pom.xml
    └── src/main/java/com/sd/client/jogo_memoria/
        ├── Application.java
        ├── Callbacks/ClienteCallback.java
        └── Fronts/
            ├── TabuleiroScreen.java
            └── CartaPanel.java
```

### Common

| Classe | Função |
|---|---|
| `Application` | Ponto de entrada auxiliar; não precisa ser executado para jogar. |
| `ResponseDto` | Transporta uma cópia do estado da partida ao cliente. |
| `PartidaInterface` | Contrato remoto dos serviços do servidor. |
| `ClienteCallbackInterface` | Contrato remoto dos serviços disponibilizados pelo cliente. |
| `EnumIdentificaJogador` | `JOGADOR_1`, `JOGADOR_2`. |
| `EnumResultadoJogada` | `PAR_ENCONTRADO`, `PAR_NAO_ENCONTRADO`. |
| `Carta` | Valor, estado descoberto, visibilidade e indicador de coringa. |
| `Jogador` | Identificação, acertos, erros e estado de conexão; total de jogadas calculado. |
| `Tabuleiro` | Gera e embaralha pares e organiza as cartas em matriz. |
| `Configuracao` | Nome do serviço RMI e portas de comunicação. |

### Server

| Classe | Função |
|---|---|
| `Application` | Inicializa estado, Registry e controller remoto. |
| `PartidaController` | Implementa o contrato RMI, valida sessões e turnos, calcula resultados, notifica clientes e monitora conexões. |
| `Partida` | Armazena estado compartilhado e reinicia a partida. |
| `ServiceTabuleiro` | Valida coordenadas, compara cartas, oculta cartas e verifica fim de jogo. |
| `ServiceCarta` | Altera visibilidade e estado de descoberta de uma carta. |

### Client

| Classe | Função |
|---|---|
| `Application` | Localiza Registry, obtém stub, exporta callback e solicita entrada. |
| `ClienteCallback` | Recebe notificações e atualizações remotas; encaminha mudanças à EDT do Swing. |
| `TabuleiroScreen` | Janela da partida, seleção de cartas, temporizador, heartbeat e mensagens finais. |
| `CartaPanel` | Componente visual de cada carta, com botão, valor e bordas de destaque. |

## Fundamentos de Java RMI

RMI permite invocar métodos de um objeto Java localizado em outra JVM. O cliente utiliza uma referência remota (stub), que encaminha chamadas e argumentos pela rede. O runtime RMI recebe a solicitação no destino, invoca o objeto exportado e devolve o resultado ou uma exceção.

### APIs utilizadas

| API | Aplicação no projeto |
|---|---|
| `java.rmi.Remote` | Interface marcadora para contratos remotos. |
| `java.rmi.RemoteException` | Exceção declarada nos métodos remotos para representar falhas de comunicação ou execução remota. |
| `UnicastRemoteObject` | Exporta `PartidaController` e `ClienteCallback`, tornando seus métodos acessíveis remotamente. |
| `LocateRegistry.createRegistry(1099)` | Cria o Registry no processo servidor. |
| `Registry.rebind(nome, objeto)` | Registra/substitui a referência remota sob o nome `PartidaRemota`. |
| `LocateRegistry.getRegistry(host, porta)` | Obtém referência ao Registry; não garante, por si só, que o destino esteja acessível. |
| `Registry.lookup(nome)` | Busca o serviço registrado e devolve sua referência remota. |
| `Serializable` | Permite transmitir DTOs e cartas por valor entre JVMs. |
| `java.rmi.server.hostname` | Define o endereço anunciado nas referências remotas exportadas pela JVM. |

### Passagem por valor e referência remota

`ResponseDto` e `Carta` implementam `Serializable`. Ao retornar um DTO, o RMI serializa seus dados e o cliente recebe uma cópia. Alterar o tabuleiro do servidor não altera automaticamente as cópias já recebidas. Por isso é necessário retornar um novo DTO ou enviá-lo por callback.

Já `ClienteCallback`, exportado como objeto remoto, é passado ao servidor como referência remota. O servidor pode invocar seus métodos sem executar o código da interface gráfica na própria JVM.

Os enums e `UUID` também são serializáveis. `Jogador` e `Tabuleiro` não precisam ser serializáveis neste desenho: o DTO carrega os contadores primitivos e a matriz `Carta[][]`, não essas instâncias completas.

### Portas e registro

| Porta TCP | Processo que escuta | Finalidade |
|---|---|---|
| 1099 | Servidor | Registry RMI: descoberta do serviço. |
| 1100 | Servidor | Métodos remotos da partida. |
| 1101 | Cada cliente | Recepção de callbacks. |

O Registry não intermedeia todas as jogadas: após `lookup`, as invocações usam a referência do controller na porta 1100. Os callbacks usam a referência exportada pelo cliente na porta 1101.

```java
Registry registry = LocateRegistry.createRegistry(1099);
PartidaInterface controller = new PartidaController();
registry.rebind("PartidaRemota", controller);
```

O construtor de `PartidaController` utiliza `super(Configuracao.getPortaServicoRmi())`; o de `ClienteCallback` utiliza `super(Configuracao.getPortaCallbackCliente())`. As portas fixas simplificam a configuração do firewall. Dois clientes em máquinas diferentes podem usar 1101 sem conflito.

## Contratos remotos

### PartidaInterface — cliente → servidor

```java
public interface PartidaInterface extends Remote {
    ResponseDto entrarNaPartida(ClienteCallbackInterface callback)
        throws RemoteException;
    ResponseDto revelarCarta(int linha, int coluna,
        EnumIdentificaJogador jogador, UUID sessao) throws RemoteException;
    ResponseDto jogada(int primeiraLinha, int primeiraColuna,
        int segundaLinha, int segundaColuna,
        EnumIdentificaJogador jogador, UUID sessao) throws RemoteException;
    ResponseDto esconderCartas(EnumIdentificaJogador jogador, UUID sessao)
        throws RemoteException;
    boolean verificarFimDeJogo() throws RemoteException;
    void sairDaPartida(EnumIdentificaJogador jogador, UUID sessao)
        throws RemoteException;
    boolean heartbeat(EnumIdentificaJogador jogador, UUID sessao)
        throws RemoteException;
}
```

| Método | Validação e efeito | Retorno |
|---|---|---|
| `entrarNaPartida(callback)` | Admite até dois clientes, registra callback e UUID, inicializa heartbeat. Ao admitir o segundo, atualiza o primeiro. | DTO individual ou `null` em caso de recusa/falha tratada. |
| `revelarCarta(linha, coluna, jogador, sessao)` | Valida sessão e turno; serviço valida coordenadas e revela carta não descoberta; notifica adversário. | DTO do solicitante ou `null` se negado. |
| `jogada(l1,c1,l2,c2,jogador,sessao)` | Valida sessão, turno, coordenadas distintas e cartas não descobertas. Compara par, contabiliza resultado, bloqueia se erro e notifica adversário. | DTO com resultado; no último par, inclui resultado final. |
| `esconderCartas(jogador,sessao)` | Valida sessão, turno e bloqueio por erro; oculta cartas temporárias, alterna turno e notifica adversário. | DTO atualizado ou `null` se negado. |
| `verificarFimDeJogo()` | Consulta se todos os pares foram descobertos. Método legado; o DTO já contém o resultado final. | `boolean`. Após reinício, consulta a partida atual, não a anterior. |
| `sairDaPartida(jogador,sessao)` | Valida sessão, encerra por desconexão e tenta notificar ambos; sessão inválida não altera estado. | `void`. |
| `heartbeat(jogador,sessao)` | Valida sessão e atualiza instante do último sinal recebido. | `true` se válida, `false` caso contrário. |

Coordenadas são índices iniciados em zero. O serviço pode lançar `IllegalArgumentException` para coordenadas inválidas, seleção duplicada ou cartas já descobertas. Uma falha de rede pode produzir `RemoteException` independentemente do resultado lógico.

### ClienteCallbackInterface — servidor → cliente

```java
public interface ClienteCallbackInterface extends Remote {
    void notificar(String mensagem) throws RemoteException;
    void atualizarPartida(ResponseDto dto) throws RemoteException;
    void encerrarPartida(String mensagem) throws RemoteException;
}
```

| Método | Uso |
|---|---|
| `notificar` | Mensagens de entrada, conexão recusada e logs. |
| `atualizarPartida` | Envia estado personalizado: início, primeira carta, resultado do par, ocultação, troca de turno e fim normal. |
| `encerrarPartida` | Comunica encerramento anormal e solicita apresentação de aviso e fechamento do cliente. |

Todos os callbacks retornam `void`. O retorno da chamada confirma apenas que o método remoto retornou, não que o usuário viu a atualização ou clicou em OK. O callback agenda a atualização via `SwingUtilities.invokeLater`, sem esperar que o diálogo seja fechado.

### ResponseDto

| Campo | Significado |
|---|---|
| `Carta[][] tabuleiro` | Estado das cartas no momento da resposta. |
| `boolean podeJogar` | Permissão calculada especificamente para o destinatário. |
| `EnumIdentificaJogador jogador` | Identidade do destinatário, não necessariamente autor da última jogada. |
| `EnumResultadoJogada jogadaResultado` | Resultado do par ou `null` quando não aplicável. |
| `int acertosJogadorUm`, `errosJogadorUm` | Contadores do jogador 1. |
| `int acertosJogadorDois`, `errosJogadorDois` | Contadores do jogador 2. |
| `boolean fimDeJogo` | Indica encerramento normal. |
| `EnumIdentificaJogador vencedor` | Vencedor; `null` representa empate somente se `fimDeJogo` for verdadeiro. |
| `UUID sessao` | Identificador individual da conexão atual. |

`getJogadasJogadorUm()` e `getJogadasJogadorDois()` calculam acertos + erros. O getter do resultado mantém a grafia original `getjogadaResultado()`.

O helper `gerarResponseDto(jogador, resultado)` centraliza a construção do DTO. O mesmo estado do tabuleiro pode gerar dois DTOs diferentes, cada qual com a identidade, sessão e permissão de seu destinatário.

## Estado e regras no servidor

- `Partida.player_um`, `Partida.player_dois`: vagas da partida.
- `Partida.tabuleiro`, `Partida.serviceTabuleiro`: matriz oficial e serviço associado.
- `Partida.jogadorDaVez`: inicia com `JOGADOR_1`.
- `Partida.aguardandoOcultarCartas`: bloqueio temporário após erro.
- `callbackPlayerUm`, `callbackPlayerDois`: referências remotas de cada cliente.
- `sessaoPlayerUm`, `sessaoPlayerDois`: UUIDs individuais.
- `ultimoHeartbeatPlayerUm`, `ultimoHeartbeatPlayerDois`: instantes monotônicos dos últimos sinais.

`partidaIniciada()` verifica a presença e conexão de ambos. `podeJogar()` exige partida iniciada, identidade correspondente ao turno, ausência de bloqueio temporário e partida não finalizada. `sessaoValida()` impede que chamadas de sessões antigas alterem uma nova partida. `alternarTurno()` troca a identidade do jogador atual.

```mermaid
stateDiagram-v2
    [*] --> Vazia
    Vazia --> Aguardando: primeiro cliente
    Aguardando --> TurnoJ1: segundo cliente
    TurnoJ1 --> TurnoJ1: acerto
    TurnoJ2 --> TurnoJ2: acerto
    TurnoJ1 --> OcultandoJ1: erro
    TurnoJ2 --> OcultandoJ2: erro
    OcultandoJ1 --> TurnoJ2: esconderCartas
    OcultandoJ2 --> TurnoJ1: esconderCartas
    TurnoJ1 --> Finalizada: último par
    TurnoJ2 --> Finalizada: último par
    Finalizada --> Vazia: resultado e limpeza
    Aguardando --> Cancelada: desconexão
    TurnoJ1 --> Cancelada: desconexão
    TurnoJ2 --> Cancelada: desconexão
    OcultandoJ1 --> Cancelada: desconexão
    OcultandoJ2 --> Cancelada: desconexão
    Cancelada --> Vazia: aviso e limpeza
```

### Geração e estados das cartas

`Tabuleiro.gerarTabuleiro()` cria dois exemplares de cada número de 1 a 8, embaralha com `Collections.shuffle` e preenche a matriz. Para tamanhos ímpares o modelo acrescenta um coringa de valor zero; no tabuleiro padrão 4 × 4 ele não existe. A lógica atual não aceita coringa como par e o ignora na verificação do fim.

| Estado | `visivel` | `descoberto` |
|---|---|---|
| Oculta | false | false |
| Revelada temporariamente | true | false |
| Par confirmado | true | true |

`ServiceCarta.revelarCarta()` torna a carta visível; `descobrirCarta()` a marca permanentemente; `esconderCarta()` não oculta cartas descobertas. `ServiceTabuleiro.verificarFimDeJogo()` retorna verdadeiro quando nenhuma carta normal permanece não descoberta.

### Concorrência

Métodos remotos do controller e o monitor de conexões são `synchronized`, serializando alterações no mesmo objeto servidor. Isso evita, por exemplo, a admissão simultânea de dois clientes na mesma vaga. A proteção depende de todas as alterações relevantes passarem pelo mesmo monitor; `static` sozinho não garante sincronização.

## Fluxos distribuídos

### 1. Inicialização do servidor

1. `Application.main()` chama `Partida.reiniciarPartida()` e gera a matriz.
2. `LocateRegistry.createRegistry()` abre a porta 1099.
3. O controller é exportado na porta 1100 pelo construtor de `UnicastRemoteObject` e inicia o monitor de conexões.
4. `registry.rebind()` registra o serviço `PartidaRemota`.
5. O processo permanece aguardando chamadas remotas.

```mermaid
sequenceDiagram
    participant A as Application Server
    participant P as Partida
    participant R as Registry
    participant S as PartidaController
    A->>P: reiniciarPartida()
    A->>R: createRegistry(1099)
    A->>S: new PartidaController()
    Note over S: Exportação na porta 1100 e monitor heartbeat
    A->>R: rebind(PartidaRemota, controller)
```

### 2. Entrada dos jogadores e início

O cliente recebe o IP do servidor por argumento (`args[0]`, com fallback `localhost`). Localiza o serviço, exporta seu callback na porta 1101 e passa a referência remota para `entrarNaPartida`. O primeiro jogador fica bloqueado até receber a atualização disparada pela entrada do segundo.

```mermaid
sequenceDiagram
    participant J1 as Cliente 1
    participant R as Registry
    participant S as Servidor
    participant J2 as Cliente 2
    J1->>R: lookup(PartidaRemota)
    R-->>J1: stub do servidor
    J1->>S: entrarNaPartida(callback1)
    S->>J1: notificar(entrada)
    S-->>J1: DTO J1, podeJogar=false, UUID1
    Note over J1: Aguarda adversário
    J2->>R: lookup(PartidaRemota)
    R-->>J2: stub do servidor
    J2->>S: entrarNaPartida(callback2)
    S->>J2: notificar(entrada)
    S->>J1: atualizarPartida(DTO J1, podeJogar=true)
    S-->>J2: DTO J2, podeJogar=false, UUID2
    Note over J1,J2: Partida iniciada; vez do J1
```

Se um terceiro cliente tentar entrar, o servidor chama `notificar("A partida já está lotada!")` e retorna `null`. O cliente não abre o tabuleiro e encerra seu processo com `System.exit(0)`. O callback recusado não substitui os registrados.

### 3. Revelação da primeira carta

```mermaid
sequenceDiagram
    participant J1 as Cliente da vez
    participant S as PartidaController
    participant T as ServiceTabuleiro
    participant J2 as Adversário
    J1->>S: revelarCarta(linha,coluna,jogador,sessao)
    S->>S: sessaoValida() e podeJogar()
    S->>T: revelarCarta(linha,coluna)
    T-->>S: Carta visível
    S->>J2: atualizarPartida(DTO adversário)
    S-->>J1: ResponseDto atualizado
    Note over J1,J2: Ambos visualizam a primeira carta
```

`TabuleiroScreen.selecionarCarta()` armazena localmente as coordenadas da primeira seleção. Não contabiliza uma jogada ainda. O servidor modifica a matriz oficial antes de notificar o adversário por `atualizarAdversario()` e retornar o DTO ao solicitante.

### 4. Segunda carta e comparação do par

```mermaid
sequenceDiagram
    participant J as Cliente da vez
    participant S as PartidaController
    participant T as ServiceTabuleiro
    participant A as Adversário
    J->>S: jogada(l1,c1,l2,c2,jogador,sessao)
    S->>S: Validar sessão e turno
    S->>T: jogada(l1,c1,l2,c2)
    T->>T: Validar e comparar cartas
    alt Par encontrado
        T-->>S: PAR_ENCONTRADO
        S->>S: registrarAcerto(); manter turno
    else Par incorreto
        T-->>S: PAR_NAO_ENCONTRADO
        S->>S: registrarErro(); bloquear jogadas
    end
    S->>A: atualizarPartida(DTO adversário)
    S-->>J: DTO solicitante com resultado
```

No acerto, as duas cartas ficam descobertas e o cliente limpa as coordenadas de seleção para iniciar novo par. No erro, ambos os jogadores ficam sem permissão temporariamente. O solicitante destaca o par incorreto em vermelho e inicia seu `javax.swing.Timer` de dois segundos.

### 5. Ocultação e alternância de turno

```mermaid
sequenceDiagram
    participant J1 as Jogador 1
    participant S as Servidor
    participant J2 as Jogador 2
    Note over J1,J2: Par incorreto visível; ambos bloqueados
    Note over J1: Timer local de 2000 ms
    J1->>S: esconderCartas(JOGADOR_1, UUID1)
    S->>S: Validar sessão, turno e bloqueio
    S->>S: Ocultar cartas não descobertas
    S->>S: alternarTurno(); liberar bloqueio
    S->>J2: atualizarPartida(DTO, podeJogar=true)
    S-->>J1: DTO, podeJogar=false
    Note over J2: Nova vez habilitada
```

A ordem é essencial: ocultar, alternar o turno, liberar o bloqueio e somente depois gerar/enviar os DTOs. Se o callback fosse enviado antes da liberação, o adversário continuaria com os botões desabilitados.

### 6. Pontuação e fim normal

O controller atualiza os contadores antes de consultar o fim do jogo. A regra de vitória usa apenas acertos; erros não desempatarão a partida.

```mermaid
sequenceDiagram
    participant J as Autor do último par
    participant S as Servidor
    participant A as Adversário
    J->>S: jogada(...)
    S->>S: Descobrir último par e registrarAcerto()
    S->>S: verificarFimDeJogo(); identificarVencedor()
    S->>S: Gerar DTO final do solicitante
    S->>A: atualizarPartida(DTO final)
    Note over A: Agenda diálogo de resultado na EDT
    S->>S: limparPartida(); reiniciarPartida()
    S-->>J: DTO final preservado
    Note over J: Exibe resultado final
    Note over J,A: Cada cliente fecha após OK
    Note over S: Disponível para nova partida
```

Exemplo para oito pares: jogador 1 com cinco acertos e três erros fez oito jogadas; jogador 2 com três acertos e quatro erros fez sete jogadas. O jogador 1 vence por 5 × 3.

A limpeza descarta jogadores, callbacks, UUIDs e timestamps; cria outro tabuleiro e serviço, restaura o turno inicial e remove o bloqueio. O DTO final deve ser gerado antes da limpeza para preservar os contadores e a matriz antiga. O servidor não precisa esperar os usuários clicarem em OK.

### 7. Fechamento voluntário da janela

`TabuleiroScreen` usa `DO_NOTHING_ON_CLOSE` e intercepta `windowClosing` via `WindowAdapter`. O método local `sairDaPartida()` bloqueia a interface, interrompe heartbeat e solicita a saída em thread separada.

```mermaid
sequenceDiagram
    participant J as Cliente que fechou a janela
    participant S as Servidor
    participant A as Adversário
    J->>S: sairDaPartida(jogador,sessao)
    S->>S: sessaoValida()
    S->>J: encerrarPartida(mensagem)
    S->>A: encerrarPartida(mensagem)
    S->>S: limparPartida()
    S-->>J: retorno void
    Note over J,A: Aviso local e encerramento após OK
```

O cliente que solicitou saída apresenta seu próprio aviso e ignora callbacks duplicados graças a `partidaEncerrada`. O adversário recebe aviso pelo callback. Se a conexão já estiver indisponível, a tentativa de notificação pode falhar; a limpeza é executada em `finally` quando as chamadas retornam ou lançam exceção.

### 8. Perda abrupta de conexão (heartbeat)

RMI não garante uma notificação imediata quando uma JVM desaparece. O projeto implementa monitoramento explícito.

- Cada cliente utiliza `ScheduledExecutorService` para chamar `heartbeat(jogador,sessao)` a cada dois segundos após a chamada anterior terminar.
- O servidor registra o instante por `System.nanoTime()` e verifica as conexões a cada dois segundos.
- Se o último sinal ultrapassar dez segundos, o servidor encerra a partida por desconexão.
- Falhas nas chamadas de atualização ao adversário também podem disparar o encerramento.
- Se o cliente receber `false` no heartbeat ou capturar `RemoteException`, apresenta um aviso local, desde que seu processo e interface ainda estejam ativos.

```mermaid
sequenceDiagram
    participant J1 as Cliente 1
    participant S as Servidor / Monitor
    participant J2 as Cliente 2
    J1->>S: heartbeat(J1,UUID1)
    S-->>J1: true
    J2->>S: heartbeat(J2,UUID2)
    S-->>J2: true
    Note over J1: Conexão perdida
    J2->>S: heartbeat(J2,UUID2)
    S-->>J2: true
    Note over S: 10 s sem sinal do J1; verificação periódica
    S->>S: encerrarPorDesconexao(J1)
    S--xJ1: Tentativa de aviso pode falhar
    S->>J2: encerrarPartida(mensagem)
    S->>S: limparPartida()
```

O tempo nominal de detecção é de aproximadamente 10–12 segundos desde o último heartbeat, se o monitor não estiver bloqueado. Não há garantia de entrega a um computador desconectado ou processo encerrado. Um cliente totalmente indisponível não pode receber uma notificação remota.

### 9. Nova partida e isolamento de sessões

Uma nova admissão recebe UUID diferente. Mesmo que reutilize `JOGADOR_1` ou `JOGADOR_2`, um cliente antigo não pode usar sua sessão anterior para jogar, ocultar cartas ou encerrar a nova partida. O método legado `verificarFimDeJogo()` não recebe UUID e apenas consulta o estado atual.

## Interface gráfica

`TabuleiroScreen` estende `JFrame`, usa `GridLayout` e cria uma matriz de `CartaPanel`. Cada botão chama `selecionarCarta(linha,coluna)`.

- `atualizarPartida(dto)` substitui o DTO local e atualiza o tabuleiro; se `fimDeJogo`, apresenta o resultado.
- `atualizarTabuleiro()` mostra valores visíveis, asteriscos nas ocultas e destaque verde nos pares descobertos.
- `atualizarEstadoBotoes()` habilita somente cartas não descobertas quando o DTO permite jogar e não há bloqueio/encerramento local.
- `marcarCartasErradas()` destaca em vermelho as cartas erradas do solicitante.
- `exibirResultadoFinal()` apresenta vencedor, acertos, erros e jogadas; interrompe heartbeat e encerra a aplicação após o diálogo.
- `encerrarPorDesconexao()` apresenta o aviso e encerra o cliente.

As atualizações vindas de callbacks são encaminhadas à Event Dispatch Thread (EDT) com `SwingUtilities.invokeLater()`. O callback mantém uma atualização pendente caso a janela ainda não tenha sido criada. O heartbeat roda em executor separado. Chamadas de jogadas ainda são síncronas na EDT, podendo causar congelamentos temporários quando a rede está lenta.

O tamanho da janela pode ser definido com `setSize()` após `pack()`, por exemplo 800 × 800, para acomodar o título e placar.

## Compilação e execução

### Pré-requisitos

- JDK 21 para compilar; Java 21 ou versão posterior compatível para executar.
- Maven para gerar os JARs (pode ser o Maven integrado ao NetBeans).
- Computadores com conectividade TCP bidirecional em uma rede confiável.
- Mesma versão das classes compartilhadas no servidor e nos clientes.

### Compilar os projetos

Na raiz `sd-jogo-memoria`, execute:

```bash
mvn -f Common-Jogo_Memoria/pom.xml clean install
mvn -f Server-Jogo_Memoria/pom.xml clean package
mvn -f Client-Jogo_Memoria/pom.xml clean package
```

No NetBeans, a alternativa é executar **Clean and Build** na mesma ordem, garantindo que o Common seja instalado no repositório Maven local. Sempre que alterar contratos RMI ou DTOs, recompile os três projetos e distribua novamente os JARs.

### Empacotamento executável

Server e Client dependem de `com.chatSD:Common-Jogo_Memoria:1.0-SNAPSHOT`. O Maven Shade Plugin 3.6.1 empacota a dependência dentro de cada JAR e configura o `Main-Class` no manifesto. A configuração compartilhada entre os dois POMs é:

```xml
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-shade-plugin</artifactId>
    <version>3.6.1</version>
    <executions>
        <execution>
            <phase>package</phase>
            <goals><goal>shade</goal></goals>
            <configuration>
                <createDependencyReducedPom>false</createDependencyReducedPom>
                <transformers>
                    <transformer implementation="org.apache.maven.plugins.shade.resource.ManifestResourceTransformer">
                        <mainClass>${exec.mainClass}</mainClass>
                    </transformer>
                </transformers>
            </configuration>
        </execution>
    </executions>
</plugin>
```

O plugin fica dentro de `build/plugins`. O POM do servidor define `exec.mainClass` como `com.sd.server.jogo_memoria.Application` e `build/finalName` como `Server`. O cliente usa `com.sd.client.jogo_memoria.Application` e `Client`. Ambos utilizam `maven.compiler.release=21` e codificação UTF-8.

Artefatos para distribuição:

```text
Server-Jogo_Memoria/target/Server.jar
Client-Jogo_Memoria/target/Client.jar
```

Não utilize os JARs com prefixo `original-`, pois não contêm necessariamente as dependências incorporadas. Não é necessário copiar o Common separadamente, nem instalar Maven ou NetBeans nas máquinas que apenas executam os JARs.

### Execução em três computadores

Exemplo de topologia (os dois primeiros IPs foram utilizados na configuração da rede; o terceiro é ilustrativo):

| Host | IPv4 | Aplicação | Portas de entrada TCP |
|---|---|---|---|
| PC 1 | 192.168.1.17 | `Server.jar` | 1099, 1100 |
| PC 2 | 192.168.1.2 | `Client.jar` | 1101 |
| PC 3 | 192.168.1.30 | `Client.jar` | 1101 |

```mermaid
flowchart TB
    S[PC 1 - Servidor\n192.168.1.17\n1099 e 1100]
    J1[PC 2 - Cliente\n192.168.1.2\n1101]
    J2[PC 3 - Cliente\n192.168.1.30\n1101]
    J1 -->|Métodos RMI| S
    J2 -->|Métodos RMI| S
    S -->|Callbacks| J1
    S -->|Callbacks| J2
```

1. Em cada computador, execute `ipconfig` para obter o IPv4 do adaptador ativo e `java -version` para conferir o Java.
2. Verifique a conectividade entre servidor e clientes usando `ping`. A ausência de resposta ICMP não prova que a comunicação TCP falha.
3. Copie `Server.jar` para o PC 1 e o mesmo `Client.jar` para os PCs 2 e 3.
4. Configure o firewall e execute os comandos abaixo pelo CMD, nas pastas dos respectivos JARs.

**PC 1 — servidor:**

```cmd
java -Djava.rmi.server.hostname=192.168.1.17 -Dsun.rmi.transport.tcp.responseTimeout=5000 -Dsun.rmi.transport.tcp.handshakeTimeout=5000 -jar Server.jar
```

**PC 2 — primeiro cliente:**

```cmd
java -Djava.rmi.server.hostname=192.168.1.2 -Dsun.rmi.transport.tcp.responseTimeout=5000 -Dsun.rmi.transport.tcp.handshakeTimeout=5000 -jar Client.jar 192.168.1.17
```

**PC 3 — segundo cliente (substitua pelo IP real):**

```cmd
java -Djava.rmi.server.hostname=192.168.1.30 -Dsun.rmi.transport.tcp.responseTimeout=5000 -Dsun.rmi.transport.tcp.handshakeTimeout=5000 -jar Client.jar 192.168.1.17
```

`java.rmi.server.hostname` é o IP do próprio host, anunciado na referência remota; o argumento após `Client.jar` é o IP do servidor. As opções `-D` devem aparecer antes de `-jar`. O jogador 1 é aquele admitido primeiro, independentemente do computador. Não execute o cliente remoto com dois cliques se ele depender do argumento de IP: o fallback é `localhost`.

As propriedades `sun.rmi.transport.tcp.*` são específicas da implementação OpenJDK e configuram limites de espera de resposta e handshake em milissegundos; não equivalem a um timeout universal para toda etapa TCP.

### Execução em dois computadores

É possível executar servidor e primeiro cliente no PC 1 (`192.168.1.17`) e o segundo cliente no PC 2 (`192.168.1.2`). Nesse caso, o primeiro cliente deve usar o IP `192.168.1.17` tanto no hostname anunciado quanto no argumento do servidor. O segundo usa seu próprio IP no hostname e o IP do servidor no argumento final.

Não há conflito de porta entre servidor (1099/1100) e cliente (1101) no mesmo host. Dois processos clientes no mesmo host, entretanto, podem disputar a porta fixa 1101.

### Firewall do Windows

Em uma rede privada confiável, abra PowerShell como administrador. No servidor:

```powershell
New-NetFirewallRule -DisplayName "Jogo Memoria Server" -Direction Inbound -Protocol TCP -LocalPort 1099,1100 -Action Allow -Profile Private -RemoteAddress LocalSubnet
```

Em cada computador cliente:

```powershell
New-NetFirewallRule -DisplayName "Jogo Memoria Client" -Direction Inbound -Protocol TCP -LocalPort 1101 -Action Allow -Profile Private -RemoteAddress LocalSubnet
```

Se um host executar os dois papéis, aplique as duas regras. Verifique o perfil com `Get-NetConnectionProfile`. Não desative o firewall e não exponha as portas RMI à internet. As regras acima pressupõem o perfil privado e hosts na sub-rede local.

### Verificar a conectividade TCP

Com o servidor em execução, nos clientes:

```powershell
Test-NetConnection 192.168.1.17 -Port 1099
Test-NetConnection 192.168.1.17 -Port 1100
```

Com os clientes em execução, no servidor:

```powershell
Test-NetConnection 192.168.1.2 -Port 1101
Test-NetConnection 192.168.1.30 -Port 1101
```

O resultado esperado é `TcpTestSucceeded : True`. O teste da porta de callback requer que o cliente já tenha exportado seu objeto remoto. O sucesso TCP é necessário, mas não suficiente para comprovar o funcionamento de todos os contratos RMI.

### Acentuação no console

Se os logs apresentarem caracteres corrompidos, padronize a codificação dos POMs e do terminal. No CMD, `chcp 65001` configura a página de códigos para UTF-8. Podem ser acrescentadas antes de `-jar` as opções:

```text
-Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8
```

### Encerrar o servidor

Use `Ctrl+C` no terminal do servidor. Se tiver sido iniciado sem console, localize o PID com `netstat -ano | findstr :1099`, confirme o processo e encerre apenas aquele PID com `taskkill /PID <PID> /F` (substitua `<PID>` pelo número real). Não encerre indiscriminadamente todos os processos Java.

## Testes

### Roteiro funcional e distribuído

| Caso | Procedimento | Resultado esperado |
|---|---|---|
| 01 | Conectar primeiro cliente | Recebe JOGADOR_1 e aguarda com tabuleiro bloqueado. |
| 02 | Conectar segundo cliente | Recebe JOGADOR_2; callback habilita J1. |
| 03 | Tentar terceiro cliente em host/porta disponível | Recebe mensagem de lotação e encerra. |
| 04 | Selecionar primeira carta | Ambos visualizam o mesmo valor. |
| 05 | Encontrar um par | Ambos visualizam par descoberto; acerto aumenta; turno permanece. |
| 06 | Errar um par | Erro aumenta; ambos bloqueados; cartas temporariamente visíveis. |
| 07 | Aguardar ocultação | Cartas escondidas e adversário habilitado. |
| 08 | Invocar jogada fora do turno | Servidor rejeita a operação. |
| 09 | Descobrir último par | Ambos recebem pontuação e resultado final; oito acertos somados no 4 × 4. |
| 10 | Fechar diálogo final | Apenas a aplicação do respectivo cliente encerra. |
| 11 | Iniciar nova partida | Novas sessões, placar zerado, tabuleiro embaralhado, turno J1. |
| 12 | Fechar janela durante jogo | Servidor cancela partida; adversário recebe aviso; vagas liberadas. |
| 13 | Encerrar à força um cliente ou retirar seu cabo | Monitor detecta ausência de sinais e cancela, sujeito a timeouts. |
| 14 | Encerrar servidor | Clientes detectam falha de comunicação e apresentam aviso, se ativos. |
| 15 | Enviar operação com UUID antigo | Operação não altera a nova partida. |
| 16 | Executar em hosts diferentes | Chamadas e callbacks funcionam nos dois sentidos, sem depender de localhost. |

Esses casos são critérios de verificação, não resultados de testes automatizados executados para esta documentação.

### Diagnóstico de erros

| Sintoma | Verificar |
|---|---|
| Cliente remoto não abre janela | Execute pelo CMD, confirme IP do servidor e examine logs de entrada. |
| `Connection refused` | Serviço ativo, porta, hostname anunciado e firewall. |
| `Connection timed out` | Conectividade TCP, isolamento Wi-Fi, firewall e callbacks. |
| `NotBoundException` | Nome `PartidaRemota` e registro do serviço. |
| `Port already in use` | Processos antigos ou dois clientes usando porta fixa no mesmo computador. |
| `UnsupportedClassVersionError` | Java 21 ou posterior compatível no host. |
| `NoClassDefFoundError` | Usar Fat JAR com Common incluído. |
| `InvalidClassException` ou falhas de contrato remoto | Recompilar e redistribuir servidor e clientes usando a mesma versão do Common. |
| Ambos os tabuleiros bloqueados | Conferir `podeJogar`, alternância e callback após ocultação ou entrada do segundo jogador. |
| Acentos incorretos | Codificação do arquivo-fonte, JVM e terminal. |

Para facilitar diagnóstico, os logs do controller registram entradas, turnos, contadores, desconexões e reinício do estado. O cliente registra recebimento de callbacks e erros de comunicação.

## Limitações e melhorias

A implementação descrita é apropriada para demonstração acadêmica em rede local, mas possui pontos a evoluir:

| Ponto | Limitação atual / melhoria sugerida |
|---|---|
| Temporizador | O cliente dispara `esconderCartas()`; um cliente que não o faça pode travar o turno. Transferir o agendamento ao servidor e vincular tarefas à sessão/partida. |
| Validação das seleções | A primeira coordenada é mantida no cliente; o servidor não garante que `jogada()` corresponda à primeira carta anteriormente revelada nem impede revelações sucessivas. Centralizar a seleção no servidor. |
| Sigilo das cartas | O DTO contém valores das cartas ocultas. Um cliente modificado pode inspecioná-los. Criar representação de visualização que omita esses valores. |
| Concorrência e callbacks | Chamadas remotas síncronas dentro de métodos `synchronized` podem atrasar heartbeat e limpeza. Usar snapshots, fila de notificações ordenada, limites de espera e envio fora do lock. |
| EDT do Swing | Chamadas de jogada e ocultação ainda podem bloquear a interface. Utilizar `SwingWorker` ou executor e aplicar respostas na EDT. |
| Fim normal e heartbeat | Uma resposta de sessão inválida pode competir com a chegada do DTO final; distinguir explicitamente sessão concluída de sessão cancelada e garantir precedência do resultado final. |
| Falhas de entrada/saída | `null` representa mais de uma situação; substituir por status explícito. Um callback de encerramento bloqueado pode atrasar a limpeza. |
| Notificações | Um cliente sem conexão não pode receber callback; avisos locais são necessários. Não existe garantia de entrega em caso de processo encerrado. |
| Autenticação e transporte | UUID protege contra sessões antigas, mas não é autenticação completa. RMI sem TLS deve permanecer em rede confiável; não expor à internet. |
| Interface | O código apresentado mostra números; associar cada par a uma imagem local para atender integralmente ao enunciado. |
| Escalabilidade | Há somente uma partida simultânea e estado em memória. Para várias salas, utilizar estado por partida em vez de atributos estáticos globais. |
| Observabilidade | Adicionar testes automatizados de serviços, testes de integração RMI e logs estruturados. |

### Relação com o enunciado acadêmico

| Critério do Trabalho 2 | Pontos previstos | Implementação relacionada |
|---|---:|---|
| Matriz sorteada, estado centralizado e controle de turnos | 8,0 | `Tabuleiro`, `Partida`, `ServiceTabuleiro`, `podeJogar()`, `alternarTurno()`. |
| Uso correto de Java RMI entre componentes distribuídos | 7,0 | Interfaces remotas, Registry, objetos exportados, stubs, DTOs e callbacks. |
| Interface jogável, pares, resultado e atualização simultânea | 6,0 | Swing, comparação de pares, pontuação e notificações; verificar requisito de imagens. |
| Integração e funcionamento entre hosts distintos | 4,0 | IPs configuráveis, portas fixas, execução em computadores diferentes; validar em teste real. |
| **Total** | **25,0** | Pontuação prevista no enunciado, não uma nota atribuída ao projeto. |

## Referências

- Enunciado **Trabalhos Finais — Sistemas Distribuídos, UFCI, 2026, versão 3**, Trabalho 02: Jogo da memória online com Java RMI.
- [Java 21 API — módulo java.rmi](https://docs.oracle.com/en/java/javase/21/docs/api/java.rmi/module-summary.html)
- [Java 21 API — UnicastRemoteObject](https://docs.oracle.com/en/java/javase/21/docs/api/java.rmi/java/rmi/server/UnicastRemoteObject.html)
- [Java 21 API — LocateRegistry](https://docs.oracle.com/en/java/javase/21/docs/api/java.rmi/java/rmi/registry/LocateRegistry.html)
- [Java 21 API — Serializable](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/io/Serializable.html)
- [Oracle — Concurrency in Swing](https://docs.oracle.com/javase/tutorial/uiswing/concurrency/)
- [Apache Maven Shade Plugin](https://maven.apache.org/plugins/maven-shade-plugin/)

## Conclusão

O projeto demonstra comunicação distribuída bidirecional com Java RMI: os clientes invocam serviços remotos da partida e o servidor invoca callbacks para distribuir alterações. O estado oficial, a autorização de turnos, a comparação dos pares e a apuração de pontuação são responsabilidades do middleware. O heartbeat e os identificadores de sessão complementam o ciclo de vida da partida, permitindo a reutilização do servidor após encerramentos normais ou cancelamentos, com as ressalvas de concorrência e rede documentadas acima.
