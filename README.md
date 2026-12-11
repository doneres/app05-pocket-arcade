# Pocket Arcade: Neon Byte Edition

App Android em Java para o trabalho avaliativo **APP 05 – Pocket Arcade**.

Uma central de fliperama com **4 desafios**: Scanner de Mensagens, Pedra-Papel-Tesoura, Código Secreto e Randomizador.

📦 **APK:** [`apk/PocketArcade.apk`](apk/PocketArcade.apk)

## Autoria

| | |
|---|---|
| **Aluno** | Douglas Neres Cavalcanti |
| **Matrícula** | 20242012000180 |
| **Curso** | Análise e Desenvolvimento de Sistemas (ADS) · PUC Goiás |
| **Disciplina** | DESENVOLVIMENTO DE APLICATIVOS P DISPOSITIVOS MOVÉIS - 2026/2 C01 |
| **Professor** | [Fernando Gonçalves Abadia](https://github.com/ferdinandiz) |
| **Entrega** | 11 de Dezembro de 2026 |

## As 6 telas

| Tela | O que faz |
|---|---|
| **1. Apresentação** (`MainActivity`) | Dados do aluno e apelido (mínimo de 3 letras) |
| **2. Central** (`CentralActivity`) | Menu rolável com os 4 desafios |
| **3. Scanner** (`ScannerActivity`) | Caracteres, palavras, vogais, texto invertido e palíndromo |
| **4. Arena PPT** (`ArenaActivity`) | Pedra, Papel e Tesoura contra a CPU, melhor de três |
| **5. Cofre** (`CofreActivity`) | Descubra 4 dígitos diferentes em até 8 tentativas |
| **6. Randomizador** (`RandomizadorActivity`) | Cadastra itens por categoria e sorteia um |

**Navegação:**
- **Voltar à Central** usa `finish()`.
- **Encerrar sessão** volta à Tela 1 e mostra o último módulo usado.

## Regras dos jogos

- **Arena:** vence quem fizer 2 pontos primeiro. Empates não contam.
- **Cofre:** as cores dão as pistas de cada dígito:
  - 🟩 posição certa
  - 🟨 existe, mas em outra posição
  - ⬜ não existe
- **Randomizador:**
  - O sorteio usa só a categoria escolhida.
  - **Segurar** um item o remove.

## O que foi usado

- **Layouts:** View Binding, ConstraintLayout, LinearLayout e NestedScrollView (com um único filho e `fillViewport`)
- **Lista:** RecyclerView com Adapter, ViewHolder e modelo `ItemSorteio`, alternando `LinearLayoutManager` e `GridLayoutManager`
- **Navegação:**
  - Intents explícitas com chaves em `Extras.java`, validadas no destino
  - `FLAG_ACTIVITY_CLEAR_TOP | FLAG_ACTIVITY_SINGLE_TOP` + `onNewIntent()`
- **Som:** `MediaPlayer` criado em `onCreate()`, pausado em `onPause()` e liberado com `release()` em `onDestroy()`
- **Animações:** XML (`res/anim/entrada_painel.xml`) e `ViewPropertyAnimator`, de 300 a 700 ms
- **Tempo do Cofre:** `System.currentTimeMillis()` no início e no fim
- **Ciclo de vida:** `Log.d()` com a tag **`CicloVida`** em `onCreate`, `onResume`, `onStop` e `onDestroy`

## Ver o ciclo de vida no Logcat

No Android Studio, abra o **Logcat** e filtre por `tag:CicloVida`. Pelo terminal:
```
adb logcat -s CicloVida
```

## Créditos

- **Imagens:** desenhos vetoriais próprios, em `res/drawable`.
- **Sons:** produção própria (chiptune), gerados pelo script `ferramentas/gerar_sons.py`.

## Como rodar

Abra a pasta no **Android Studio** e clique em **Run ▶**. Ou pelo terminal:
```
.\gradlew.bat installDebug
```
