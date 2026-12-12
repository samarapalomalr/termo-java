<h1 align="center">🟩🟨⬜ TERMO em Java</h1>

<p align="center">
  <b>O Wordle em português, feito do zero em Java com interface gráfica Swing.</b><br/>
  Trabalho prático de Programação Orientada a Objetos (BCC221) · Ciência da Computação · UFOP · 2025
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white"/>
  <img src="https://img.shields.io/badge/Swing-GUI-5382A1?style=for-the-badge"/>
  <img src="https://img.shields.io/badge/POO-Orientação_a_Objetos-8B5CF6?style=for-the-badge"/>
</p>

<p align="center">
  <img src="assets/demo.gif" alt="Demonstração do TERMO: login e partidas" width="340"/>
</p>

---

## 🎮 Como funciona

O objetivo é descobrir a **palavra secreta de 5 letras** em até **6 tentativas**. A cada palpite, cada letra recebe uma cor:

| Cor | Significado |
|---|---|
| 🟩 Verde | A letra está na palavra e na **posição certa** |
| 🟨 Amarelo | A letra está na palavra, mas em **outra posição** |
| ⬜ Cinza | A letra **não está** na palavra |

## ✨ Funcionalidades

- 🎨 **Interface moderna em tema escuro**, feita só com Swing (sem bibliotecas externas)
- 🎞️ **Animações**: as letras surgem ao digitar, as peças viram uma a uma para revelar as cores, a linha treme quando o palpite é inválido e as peças pulam quando você acerta
- 🟩 **Legenda das cores** sempre visível abaixo do tabuleiro
- ⌨️ **Teclado na tela** que mostra as letras já usadas com as cores das dicas, além do teclado físico (letras, Enter e Backspace)
- 💬 **Avisos flutuantes** no lugar das janelas de erro ("Essa palavra não está na lista", "Você já tentou essa palavra"...) e todas as caixas de diálogo no mesmo estilo do jogo
- 🏆 **Card de resultado** ao fim da partida, com a palavra secreta e as estatísticas
- 🔐 **Login e cadastro de jogadores**, com os dados salvos em arquivo
- 🎲 **Palavra sorteada** de um banco com quase mil palavras em português
- 🔤 **Acentos e cedilha ignorados**: dá para digitar "âmago" ou "amago"
- 📊 **Estatísticas por jogador**: partidas, vitórias, derrotas, % de vitórias, sequência atual e melhor sequência, salvas entre uma sessão e outra
- 🔁 **Nova partida** a qualquer momento e **troca de conta** sem fechar o jogo

## 🧱 Arquitetura

Cada classe tem uma responsabilidade bem definida:

| Classe | Responsabilidade |
|---|---|
| `Main` | Ponto de entrada: faz o login e abre o jogo |
| `TermoGUI` | Tela do jogo: tabuleiro, teclado virtual, animações, avisos e cards |
| `Tema` | Identidade visual compartilhada: cores, fontes, componentes arredondados e caixas de diálogo |
| `Armazenamento` | Define onde os dados ficam salvos (pasta `dados/`) |
| `TermoGame` | Regras da partida: tentativas, vitória, derrota e limite de 6 palpites |
| `PalavraUtils` | Carrega o banco de palavras, sorteia a palavra secreta e valida os palpites |
| `Estatisticas` | Guarda e atualiza o desempenho de cada jogador em arquivo |
| `UsuarioManager` | Login e cadastro de usuários (tela de entrada) |

Conceitos de POO aplicados: **classes e objetos, encapsulamento, associação entre classes, herança** (`TermoGUI extends JFrame`), **manipulação de arquivos** e uso da biblioteca **Swing**.

## 🚀 Como rodar

Pré-requisito: **Java 17 ou mais recente** (JDK).

```bash
git clone https://github.com/samarapalomalr/termo-java.git
cd termo-java
javac -encoding UTF-8 -d bin src/*.java
java -cp bin Main palavras.txt
```

Na primeira vez, digite um usuário e uma senha para se cadastrar e depois entre com os mesmos dados.

> Os dados ficam na pasta `dados/`, criada automaticamente: `dados/usuarios.txt` guarda os jogadores e `dados/estatisticas/<usuario>.dat` guarda as estatísticas de cada um. Essa pasta não vai para o repositório.

## 📁 Estrutura

```
termo-java/
├── assets/         # GIF de demonstração
├── src/            # código-fonte Java
├── dados/          # criada ao jogar: usuários e estatísticas (fora do Git)
├── palavras.txt    # banco de palavras de 5 letras
└── README.md
```

---

Inspirado no [term.ooo](https://term.ooo/).
