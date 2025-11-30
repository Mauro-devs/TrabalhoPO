# Instruções de Estudo - Trabalho de Pesquisa e Ordenação

## Índice
1. [Visão Geral do Projeto](#visão-geral-do-projeto)
2. [Classe Reserva](#classe-reserva)
3. [Métodos Auxiliares Comuns](#métodos-auxiliares-comuns)
4. [Algoritmos de Ordenação](#algoritmos-de-ordenação)
   - [HeapSort](#heapsort)
   - [QuickSort](#quicksort)
   - [QuickSort com Inserção Direta](#quicksort-com-inserção-direta)
5. [Estruturas de Pesquisa](#estruturas-de-pesquisa)
   - [Árvore Binária de Busca (ABB)](#árvore-binária-de-busca-abb)
   - [Árvore AVL](#árvore-avl)
   - [Tabela Hash Encadeada](#tabela-hash-encadeada)

---

## Visão Geral do Projeto

Este projeto implementa diversos algoritmos de **ordenação** e **pesquisa** para gerenciar reservas de voos. O sistema lê arquivos de texto contendo informações de reservas, aplica algoritmos de ordenação e pesquisa, e gera arquivos de saída com os resultados.

**Estrutura de Dados Principal:** Cada reserva contém:
- Código da reserva
- Nome do passageiro
- Número do voo
- Data
- Assento

---

## Classe Reserva

### Construtor `Reserva(String linha)`

**Fluxo de Execução:**

```
1. Recebe uma linha de texto no formato: "CODIGO;NOME;VOO;DATA;ASSENTO"
2. Inicializa todos os atributos como strings vazias (evita NullPointerException)
3. Divide a linha usando ";" como separador
4. Se houver pelo menos 5 partes:
   - atribui cada parte ao campo correspondente
   - aplica trim() para remover espaços em branco
```

**Propósito:** Transformar uma linha de texto em um objeto estruturado, facilitando a manipulação dos dados.

---

### Método `comparar(Reserva reservaNova)`

**Fluxo de Execução:**

```
1. Compara os NOMES das duas reservas usando compareTo()
2. Se os nomes forem diferentes (resultado != 0):
   - Retorna o resultado da comparação
   - Valores negativos: this vem ANTES de reservaNova
   - Valores positivos: this vem DEPOIS de reservaNova
3. Se os nomes forem iguais (resultado == 0):
   - Desempata comparando os CÓDIGOS das reservas
   - Garante ordenação consistente mesmo para nomes repetidos
```

**Propósito:** Estabelecer uma ordem total entre reservas, essencial para todos os algoritmos de ordenação e pesquisa implementados.

---

## Métodos Auxiliares Comuns

Os seguintes métodos são utilizados em múltiplas classes do projeto. Serão explicados aqui uma única vez:

### `lerNomesArquivosTxt(String diretorio)`

**Usado em:** MainHeapSort, MainQuickSort, MainQuickDireta, MainABB, MainAVL, MainHashing

**Fluxo de Execução:**

```
1. Cria uma lista vazia para armazenar os nomes dos arquivos
2. Converte o caminho do diretório em um objeto Path
3. Verifica se o diretório existe e é válido
4. Usa DirectoryStream para ler os arquivos .txt do diretório
   - DirectoryStream é eficiente: carrega arquivos sob demanda
   - Aplica filtro "*.txt" para pegar apenas arquivos de texto
5. Para cada arquivo encontrado:
   - Verifica se o nome começa com "Reserva" (em ABB, AVL e Hashing)
   - Adiciona o nome do arquivo à lista
6. Retorna a lista de nomes
```

**Propósito:** Localizar automaticamente todos os arquivos de teste no diretório especificado, evitando hardcoding de nomes de arquivos.

---

### `criarDiretorio(String caminho)` / `criarDiretorioSeNaoExistir(String caminho)`

**Usado em:** MainHeapSort, MainQuickSort, MainQuickDireta, MainABB, MainAVL, MainHashing

**Fluxo de Execução:**

```
1. Cria um objeto File com o caminho fornecido
2. Verifica se o diretório já existe
3. Se não existir:
   - Chama mkdirs() para criar o diretório e todos os pais necessários
   - Informa o sucesso ou falha da operação
```

**Propósito:** Garantir que o diretório de saída existe antes de tentar salvar arquivos, evitando erros de IO.

---

### `lerArquivo(String nomeArquivo, List<Reserva> list)`

**Usado em:** MainHeapSort, MainQuickSort, MainQuickDireta, MainABB, MainAVL, MainHashing

**Fluxo de Execução:**

```
1. Abre o arquivo usando FileReader e BufferedReader (try-with-resources)
2. Lê o arquivo linha por linha
3. Para cada linha não vazia:
   - Cria um novo objeto Reserva passando a linha
   - Adiciona o objeto à lista
4. Os recursos são fechados automaticamente pelo try-with-resources
5. Captura e trata exceções de IO
```

**Propósito:** Carregar os dados de reservas do arquivo para a memória, convertendo linhas de texto em objetos Reserva.

---

### `guardarResultado(List<Reserva> ordenada, String caminhoPasta, String nomeArquivo)`

**Usado em:** MainHeapSort, MainQuickSort, MainQuickDireta

**Fluxo de Execução:**

```
1. Concatena caminhoPasta + nomeArquivo para formar o caminho completo
2. Abre arquivo de saída usando FileWriter e BufferedWriter
3. Para cada Reserva na lista ordenada:
   - Escreve a linha original completa (método getLinha())
   - Adiciona uma nova linha
4. Fecha os recursos automaticamente
5. Informa o caminho onde o arquivo foi salvo
```

**Propósito:** Salvar os resultados da ordenação em arquivo de texto, mantendo o formato original das linhas.

---

### `lerArquivoNomes(String nomeArquivo, List<String> list)`

**Usado em:** MainABB, MainAVL, MainHashing

**Fluxo de Execução:**

```
1. Abre o arquivo "nome.txt" que contém os nomes a serem pesquisados
2. Lê cada linha do arquivo
3. Para cada linha não vazia:
   - Aplica trim() para remover espaços
   - Adiciona o nome à lista
4. Fecha os recursos automaticamente
```

**Propósito:** Carregar a lista de nomes que serão usados nas operações de pesquisa.

---

### `guardarResultadoFormatado(Map<String, List<Reserva>> resultados, ...)`

**Usado em:** MainABB, MainAVL, MainHashing

**Fluxo de Execução:**

```
1. Cria o caminho completo do arquivo de saída
2. Escreve o cabeçalho com informações do arquivo de entrada
3. Separa os resultados em duas listas:
   - encontrados: nomes que tiveram reservas encontradas
   - naoEncontrados: nomes sem reservas
4. Concatena as listas (encontrados primeiro)
5. Para cada nome na ordem:
   - Escreve o nome
   - Se houver reservas:
     * Escreve detalhes de cada reserva (código, voo, data, assento)
     * Escreve o total de reservas
   - Se não houver:
     * Escreve "NÃO TEM RESERVA"
6. Salva e fecha o arquivo
```

**Propósito:** Gerar um relatório formatado e legível dos resultados da pesquisa, organizando por nomes encontrados primeiro.

---

## Algoritmos de Ordenação

### HeapSort

**Arquivo:** `MainHeapSort.java`

O HeapSort é um algoritmo de ordenação baseado na estrutura de dados **heap** (monte). Ele funciona em duas fases principais:

#### Fase 1: Construção do Heap Máximo

**Método:** `heapSort(List<Reserva> list)`

**Fluxo de Execução:**

```
1. Define a posição direita (dir) como o último índice da lista
2. Define a posição esquerda (esq) como o pai do último elemento: (dir-1)/2
3. CONSTRUÇÃO DO HEAP (laço descendente):
   enquanto esq >= 0:
     a) Chama refazHeap(esq, tamanho-1, list)
        - Garante que a subárvore com raiz em 'esq' seja um heap máximo
     b) Decrementa esq (esq--)
        - Move para o próximo pai à esquerda
   RESULTADO: Lista transformada em heap máximo
```

**Por que da direita para esquerda?**
- Começamos dos nós folhas (que já são heaps válidos)
- Subimos gradualmente até a raiz
- Garante que cada subárvore seja um heap válido antes de processar seu pai

---

#### Fase 2: Ordenação

**Continuação do método `heapSort`:**

```
4. ORDENAÇÃO (laço descendente):
   enquanto dir > 0:
     a) Troca o primeiro elemento (máximo) com o último não ordenado (dir)
        - O maior elemento vai para sua posição final
     b) Decrementa dir
        - Reduz o tamanho do heap
     c) Chama refazHeap(0, dir, list)
        - Restaura a propriedade de heap na parte não ordenada
   RESULTADO: Lista completamente ordenada
```

---

#### Método Auxiliar: `refazHeap(int esq, int dir, List<Reserva> list)`

**Fluxo Detalhado:**

```
ENTRADA:
  - esq: índice da raiz da subárvore a refazer
  - dir: limite direito (último índice válido)
  - list: lista de reservas

PROCESSO:
1. Inicialização:
   i = esq (índice atual)
   mF = 2*i+1 (índice do filho esquerdo)
   raiz = list.get(i) (armazena o valor da raiz)
   heap = false (flag de controle)

2. Enquanto (mF <= dir) E (heap == false):
   
   a) Se existem dois filhos (mF < dir):
      - Compara filho esquerdo com filho direito
      - Se filho direito é MAIOR:
        * mF++ (seleciona filho direito)
      - Resultado: mF aponta para o MAIOR filho
   
   b) Compara raiz com o maior filho:
      Se raiz < maiorFilho:
        - Move o filho para cima (posição i)
        - Atualiza i = mF
        - Calcula novo mF = 2*i+1
        - Desce na árvore
      Senão:
        - heap = true (propriedade satisfeita)
        - Termina o loop

3. Coloca a raiz na posição final (i)
   - Completa o movimento descendente
```

**Papel no HeapSort:**
- **Na construção:** Garante que cada subárvore seja um heap máximo
- **Na ordenação:** Restaura o heap após remover o máximo

**Complexidade:** O(log n) por chamada, onde n é o tamanho do heap

---

### QuickSort

**Arquivo:** `MainQuickSort.java`

O QuickSort é um algoritmo de ordenação baseado na estratégia **dividir para conquistar**, usando um **pivô** para particionar a lista.

#### Método Público: `quickSort(List<Reserva> list)`

**Fluxo de Execução:**

```
1. Verifica se a lista está vazia
2. Se não estiver vazia:
   - Chama ordena(0, list.size()-1, list)
   - Passa os índices inicial e final da lista
```

**Propósito:** Interface pública simples que delega para o método recursivo.

---

#### Método Recursivo: `ordena(int esq, int dir, List<Reserva> list)`

**Fluxo Detalhado:**

```
ENTRADA:
  - esq: limite esquerdo do subvetor
  - dir: limite direito do subvetor
  - list: lista a ser ordenada

PROCESSO:
1. Inicialização:
   i = esq (índice que avança da esquerda)
   j = dir (índice que recua da direita)
   elementoPivo = list.get((i+j)/2) (elemento do meio)

2. PARTICIONAMENTO:
   faça:
     a) BUSCA DA ESQUERDA:
        enquanto list.get(i) < pivo:
          i++ (avança)
        PARADA: encontrou elemento >= pivo ou alcançou j
     
     b) BUSCA DA DIREITA:
        enquanto list.get(j) > pivo:
          j-- (recua)
        PARADA: encontrou elemento <= pivo ou alcançou i
     
     c) TROCA (se i <= j):
        - Troca list.get(i) com list.get(j)
        - i++, j--
        - Continua a partição
   
   enquanto i <= j

   RESULTADO DA PARTIÇÃO:
   - Elementos à esquerda de j são <= pivo
   - Elementos à direita de i são >= pivo

3. CHAMADAS RECURSIVAS:
   a) Se esq < j:
      - ordena(esq, j, list)
      - Ordena a parte esquerda
   
   b) Se dir > i:
      - ordena(i, dir, list)
      - Ordena a parte direita

CASO BASE: esq >= dir (subvetor com 0 ou 1 elemento)
```

**Visualização do Particionamento:**

```
ANTES:  [8, 3, 7, 1, 5, 9, 2]
        esq=0, dir=6, pivo=1 (elemento do meio)

BUSCA:
  i avança: 8 > 1 (para)
  j recua:  2 > 1 (continua), 9 > 1 (continua), 5 > 1 (continua), 1 == 1 (para)
  
TROCA: [1, 3, 7, 8, 5, 9, 2]
  i=1, j=0

DEPOIS DA PARTIÇÃO:
  [1] | [3, 7, 8, 5, 9, 2]
   j     i
  
Recursão esquerda: [1] (já ordenado)
Recursão direita: [3, 7, 8, 5, 9, 2]
```

**Complexidade:**
- **Melhor caso:** O(n log n) - pivô sempre divide ao meio
- **Pior caso:** O(n²) - pivô sempre no extremo
- **Caso médio:** O(n log n)

---

### QuickSort com Inserção Direta

**Arquivo:** `MainQuickDireta.java`

Esta é uma **otimização híbrida** que combina QuickSort com Inserção Direta para melhorar o desempenho.

#### Estratégia de Otimização

**Problema com QuickSort Puro:**
- RecursÃo tem overhead para subvetores pequenos
- Inserção Direta é mais eficiente para poucos elementos

**Solução:**
- Quando o subvetor tem ≤ 20 elementos → usa Inserção Direta
- Quando > 20 elementos → usa QuickSort

---

#### Método: `ordena(int esq, int dir, List<Reserva> list)`

**Fluxo de Execução:**

```
1. Calcula tamanho = dir - esq + 1

2. DECISÃO DE ALGORITMO:
   Se tamanho <= 20:
     - Chama insercaoDireta(list, esq, dir)
     - Retorna (não continua com QuickSort)
   
3. Se tamanho > 20:
   - Executa QuickSort normal
   - Processo idêntico ao QuickSort padrão explicado acima
```

---

#### Método: `insercaoDireta(List<Reserva> list, int esq, int dir)`

**Fluxo Detalhado:**

```
ENTRADA:
  - list: lista a ordenar
  - esq: início do subvetor
  - dir: fim do subvetor

PROCESSO:
Para i de (esq+1) até dir:
  
  1. ARMAZENA o elemento atual:
     temp = list.get(i)
     j = i-1
  
  2. BUSCA A POSIÇÃO:
     enquanto (j >= esq) E (list.get(j) > temp):
       - list.set(j+1, list.get(j))  (desloca para direita)
       - j--
     
     PARADA quando:
       - j < esq (chegou no início), OU
       - list.get(j) <= temp (encontrou posição)
  
  3. INSERE o elemento:
     list.set(j+1, temp)
```

**Exemplo Visual:**

```
Subvetor: [5, 2, 8, 3], esq=0, dir=3

Iteração i=1 (elemento 2):
  [5, 2, 8, 3]
   j  i
  
  2 < 5: desloca 5 → [5, 5, 8, 3]
  j=-1: insere 2 → [2, 5, 8, 3]

Iteração i=2 (elemento 8):
  [2, 5, 8, 3]
         j  i
  
  8 >= 5: não desloca
  insere 8 → [2, 5, 8, 3] (sem mudança)

Iteração i=3 (elemento 3):
  [2, 5, 8, 3]
         j  i
  
  3 < 8: desloca 8 → [2, 5, 8, 8]
  3 < 5: desloca 5 → [2, 5, 5, 8]
  3 > 2: para
  insere 3 → [2, 3, 5, 8]

RESULTADO: [2, 3, 5, 8]
```

**Por que funciona melhor para subvetores pequenos:**
- Menos overhead de recursão
- Poucos deslocamentos necessários
- Cache-friendly (acesso sequencial)

---

## Estruturas de Pesquisa

### Árvore Binária de Busca (ABB)

**Arquivos:** `ArvoreABB.java`, `NoABB.java`, `MainABB.java`

A ABB é uma estrutura de dados em árvore onde cada nó tem no máximo dois filhos, com a propriedade:
- **Filho esquerdo:** valores menores
- **Filho direito:** valores maiores ou iguais

---

#### Classe `NoABB`

**Atributos:**
```java
- Reserva reserva      // Dados armazenados
- NoABB esq           // Filho esquerdo
- NoABB dir           // Filho direito
```

**Métodos:** Getters e Setters básicos

---

#### Método: `inserir(Reserva reserva)` (público)

**Fluxo de Execução:**

```
1. Se raiz == null:
   - Cria novo nó como raiz
   - Incrementa quantidade
2. Senão:
   - Chama inserir(reserva, raiz)
   - Delega para método iterativo
```

---

#### Método: `inserir(Reserva reserva, NoABB atual)` (privado iterativo)

**Fluxo Detalhado:**

```
ENTRADA:
  - reserva: dado a inserir
  - atual: nó a partir do qual buscar posição

PROCESSO (loop infinito com returns):
1. Compara reserva com atual.getReserva()
   comparacao = reserva.comparar(atual.getReserva())

2. Se comparacao < 0 (vai para ESQUERDA):
   a) Se atual.getEsq() == null:
      - Cria novo nó à esquerda
      - Incrementa quantidade
      - RETORNA (termina inserção)
   b) Senão:
      - atual = atual.getEsq()
      - Continua descendo

3. Se comparacao >= 0 (vai para DIREITA):
   a) Se atual.getDir() == null:
      - Cria novo nó à direita
      - Incrementa quantidade
      - RETORNA (termina inserção)
   b) Senão:
      - atual = atual.getDir()
      - Continua descendo
```

**Por que iterativo em vez de recursivo?**
- Evita estouro de pilha com árvores grandes
- Menor overhead de chamadas de função
- Melhor desempenho

---

#### Método: `balancear()`

**Fluxo de Execução:**

```
1. COLETA:
   - Cria lista vazia
   - Chama coletarInOrder(raiz, lista)
   - RESULTADO: lista ordenada de reservas

2. RECONSTRUÇÃO:
   - Chama construirArvoreBalanceada(lista, 0, tamanho-1)
   - Atribui o resultado à raiz
   - RESULTADO: árvore perfeitamente balanceada
```

---

#### Método: `coletarInOrder(NoABB no, List<Reserva> list)` (iterativo)

**Fluxo Detalhado:**

```
ALGORITMO: Percurso em ordem (in-order) iterativo usando pilha

SETUP:
- Cria pilha vazia
- atual = no (raiz)

PROCESSO:
enquanto (atual != null) OU (pilha não vazia):
  
  1. DESCIDA À ESQUERDA:
     enquanto atual != null:
       - Empilha atual
       - atual = atual.getEsq()
     RESULTADO: chegou no nó mais à esquerda
  
  2. PROCESSAMENTO:
     - Desempilha topo → atual
     - Adiciona atual.getReserva() à lista
  
  3. MOVIMENTO PARA DIREITA:
     - atual = atual.getDir()
     - Volta ao passo 1

ORDEM DE VISITA: Esquerda → Raiz → Direita (crescente)
```

**Exemplo Visual:**

```
Árvore:
      5
     / \
    3   7
   /   / \
  1   6   9

Execução:
1. Desce à esquerda: empilha 5, 3, 1
   Pilha: [5, 3, 1]

2. Desempilha 1 → adiciona 1 à lista
   Pilha: [5, 3]
   Lista: [1]

3. 1.dir=null, desempilha 3 → adiciona 3
   Pilha: [5]
   Lista: [1, 3]

4. 3.dir=null, desempilha 5 → adiciona 5
   Pilha: []
   Lista: [1, 3, 5]

5. 5.dir=7, empilha 7, depois 6
   Pilha: [7, 6]

6. Desempilha 6 → adiciona 6
   Pilha: [7]
   Lista: [1, 3, 5, 6]

7. Desempilha 7 → adiciona 7
   Pilha: []
   Lista: [1, 3, 5, 6, 7]

8. 7.dir=9, empilha 9, desempilha → adiciona 9
   Lista final: [1, 3, 5, 6, 7, 9]
```

---

#### Método: `construirArvoreBalanceada(List<Reserva> list, int inicio, int fim)` (recursivo)

**Fluxo de Execução:**

```
CASO BASE:
  Se inicio > fim:
    RETORNA null

CASO RECURSIVO:
1. meio = (inicio + fim) / 2
2. Cria novo nó com list.get(meio)
3. no.setEsq(construirArvoreBalanceada(list, inicio, meio-1))
   - Constrói subárvore esquerda
4. no.setDir(construirArvoreBalanceada(list, meio+1, fim))
   - Constrói subárvore direita
5. RETORNA no
```

**Exemplo:**

```
Lista ordenada: [1, 3, 5, 6, 7, 9]

Chamada inicial: construir(list, 0, 5)

1. meio = 2, cria nó 5
   /    \
  ?      ?

2. Esquerda: construir(list, 0, 1)
   meio = 0, cria nó 1
      \
       ?
   
   Direita de 1: construir(list, 1, 1)
   meio = 1, cria nó 3
   
   Resultado:  1
                \
                 3

3. Direita de 5: construir(list, 3, 5)
   meio = 4, cria nó 7
   /    \
  ?      ?
  
   Esquerda de 7: construir(list, 3, 3)
   meio = 3, cria nó 6
   
   Direita de 7: construir(list, 5, 5)
   meio = 5, cria nó 9
   
   Resultado:  7
              / \
             6   9

ÁRVORE FINAL:
      5
     / \
    1   7
     \ / \
     3 6  9
```

**Por que essa árvore é balanceada?**
- Sempre escolhe o elemento do meio como raiz
- Garante que as subárvores esquerda e direita têm tamanhos similares
- Altura = O(log n)

---

#### Método: `buscar(String nomeBusca)`

**Fluxo de Execução:**

```
1. Cria lista vazia para resultados
2. Verifica se nomeBusca não é null
3. Chama buscaRecursiva(raiz, nomeBusca.trim(), resultados)
4. RETORNA lista de resultados
```

---

#### Método: `buscaRecursiva(NoABB no, String nomeBusca, List<Reserva> resultados)`

**Fluxo Detalhado:**

```
CASO BASE:
  Se no == null:
    RETORNA (não encontrou)

PROCESSO:
1. nomeNo = no.getReserva().getNome()
2. comparacao = nomeBusca.compareTo(nomeNo)

3. NAVEGAÇÃO NA ÁRVORE:
   
   a) Se comparacao < 0 (nome buscado é MENOR):
      - buscaRecursiva(no.getEsq(), ...)
      - Busca à esquerda
   
   b) Se comparacao > 0 (nome buscado é MAIOR):
      - buscaRecursiva(no.getDir(), ...)
      - Busca à direita
   
   c) Se comparacao == 0 (ENCONTROU):
      - Adiciona no.getReserva() aos resultados
      - buscaRecursiva(no.getDir(), ...)
      - Continua à DIREITA para encontrar duplicatas
```

**Por que busca à direita após encontrar?**
- Podem existir múltiplas reservas com o mesmo nome
- Como nomes iguais vão para a direita (comparar retorna >= 0)
- Precisamos explorar a subárvore direita para encontrar todas

**Exemplo:**

```
Árvore:
        CARLOS
       /      \
   ANA         JOSE
              /    \
         JOSE      MARIA
         
Busca por "JOSE":
1. Compara com CARLOS: "JOSE" > "CARLOS" → vai direita
2. Compara com JOSE: "JOSE" == "JOSE" → ADICIONA
3. Busca à direita de JOSE
4. Compara com MARIA: "JOSE" < "MARIA" → vai esquerda (null)
5. Volta e encontra JOSE (filho esquerdo de MARIA)
6. ADICIONA esse JOSE também

Resultado: [JOSE, JOSE] (duas reservas)
```

---

### Árvore AVL

**Arquivos:** `ArvoreAvl.java`, `NoAvl.java`, `MainAVL.java`

A AVL é uma **ABB auto-balanceada** que mantém a diferença de altura entre subárvores esquerda e direita ≤ 1 através de rotações.

**Fator de Balanceamento (FB):**
```
FB = altura(subárvore_esquerda) - altura(subárvore_direita)

Valores válidos: -1, 0, +1
  FB = -1: subárvore esquerda é 1 nível menor
  FB =  0: subárvores têm mesma altura
  FB = +1: subárvore esquerda é 1 nível maior
```

---

#### Classe `NoAvl`

**Atributos:**
```java
- Reserva reserva            // Dados armazenados
- NoAvl esq, dir            // Filhos
- int fatorBalanceamento    // FB do nó
```

---

#### Método: `inserir(Reserva reserva)` (público)

**Fluxo de Execução:**

```
1. Chama this.raiz = inserir(reserva, this.raiz)
2. Atualiza a raiz com o resultado da inserção
   (pode mudar devido a rotações)
```

---

#### Método: `inserir(Reserva reserva, NoAvl no)` (privado recursivo)

**Fluxo Detalhado:**

```
CASO BASE:
  Se no == null:
    - Cria novo nó
    - this.balancear = true (indica que altura aumentou)
    - Incrementa quantidade
    - RETORNA novo nó

CASO RECURSIVO:
1. comparacao = reserva.comparar(no.getReserva())

2. INSERÇÃO À ESQUERDA (comparacao < 0):
   a) no.setEsq(inserir(reserva, no.getEsq()))
      - Insere recursivamente na subárvore esquerda
   b) Se this.balancear == true:
      - no = balancearDir(no)
      - Pode precisar rotacionar

3. INSERÇÃO À DIREITA (comparacao > 0):
   a) no.setDir(inserir(reserva, no.getDir()))
      - Insere recursivamente na subárvore direita
   b) Se this.balancear == true:
      - no = balancearEsq(no)
      - Pode precisar rotacionar

4. DUPLICATA (comparacao == 0):
   - this.balancear = false
   - Não insere (ignora duplicatas)

5. RETORNA no (possivelmente rotacionado)
```

---

#### Método: `balancearDir(NoAvl no)`

**Propósito:** Balancear após inserção à ESQUERDA

**Fluxo de Execução:**

```
Se this.balancear == false:
  RETORNA no (sem mudanças)

De acordo com FB atual do nó:

CASO 1: FB == 1
  - Estava equilibrado, agora pende 1 para esquerda
  - no.setFatorBalanceamento(0)
  - this.balancear = false
  - Altura do nó não mudou para o pai
  - RETORNA no

CASO 2: FB == 0
  - Estava pendendo para direita, agora equilibrado
  - no.setFatorBalanceamento(-1)
  - this.balancear permanece true
  - Altura aumentou para o pai
  - RETORNA no

CASO 3: FB == -1
  - Estava pendendo para esquerda, agora CRÍTICO
  - no = rotacaoDireita(no)
  - Rotação necessária para restaurar equilíbrio
  - RETORNA nó rotacionado
```

**Visualização dos Casos:**

```
CASO 1: FB = 1
ANTES:    no (FB=1)        DEPOIS:   no (FB=0)
         /  \                       /  \
        A    B             novo→  A    B
       (h) (h-1)                 (h+1) (h-1)
  
  Inserção em A aumentou altura
  Árvore ainda balanceada, FB atualizado

CASO 2: FB = 0
ANTES:    no (FB=0)        DEPOIS:   no (FB=-1)
         /  \                       /  \
        A    B             novo→  A    B
       (h) (h)                   (h+1) (h)
  
  Inserção em A aumentou altura
  Altura de 'no' aumentou para o pai

CASO 3: FB = -1
ANTES:    no (FB=-1)       DEPOIS: ROTAÇÃO NECESSÁRIA
         /  \
        A    B
      (h+1) (h)
               
  novo→ A (h+2)
  
  Desequilíbrio! FB = -2
  Precisa rotacionar
```

---

#### Método: `balancearEsq(NoAvl no)`

**Propósito:** Balancear após inserção à DIREITA

**Fluxo de Execução:**

```
Espelhamento de balancearDir:

CASO 1: FB == -1
  - no.setFatorBalanceamento(0)
  - this.balancear = false

CASO 2: FB == 0
  - no.setFatorBalanceamento(1)
  - this.balancear permanece true

CASO 3: FB == 1
  - no = rotacaoEsquerda(no)
  
RETORNA no (possivelmente rotacionado)
```

---

#### Método: `rotacaoDireita(NoAvl no)`

**Propósito:** Corrigir desbalanceamento à esquerda

**Casos:**

1. **Rotação Simples à Direita:** Quando filho esquerdo tem FB = -1
2. **Rotação Dupla à Direita:** Quando filho esquerdo tem FB = +1

---

##### Rotação Simples à Direita

**Condição:** temp1.getFatorBalanceamento() == -1

**Fluxo:**

```
ANTES:
      no (FB=-2)
     /
  temp1 (FB=-1)
   /
  A

TRANSFORMAÇÃO:
1. no.setEsq(temp1.getDir())
   - temp1.dir vira filho esquerdo de 'no'
   
2. temp1.setDir(no)
   - 'no' vira filho direito de temp1
   
3. Atualiza FB:
   - no.setFatorBalanceamento(0)
   - temp1.setFatorBalanceamento(0)
   
4. no = temp1
   - temp1 vira a nova raiz

DEPOIS:
    temp1 (FB=0)
    /    \
   A      no (FB=0)

RESULTADO: Árvore balanceada
```

**Explicação Visual:**

```
PASSO A PASSO:

Original:
      5 (no, FB=-2)
     /
    3 (temp1, FB=-1)
   / \
  1   4

Passo 1: no.esq = temp1.dir
      5 (no)
     /
    4 (agora filho de 5)
    
    3 (temp1)
   /
  1

Passo 2: temp1.dir = no
    3 (temp1)
   / \
  1   5 (no)
     /
    4

Final:
    3 (FB=0)
   / \
  1   5 (FB=0)
     /
    4

Altura de 5 diminuiu
Árvore balanceada!
```

---

##### Rotação Dupla à Direita

**Condição:** temp1.getFatorBalanceamento() == +1

**Fluxo:**

```
SITUAÇÃO:
      no (FB=-2)
     /
  temp1 (FB=+1)
      \
     temp2
     
PROBLEMA: Inserção foi na subárvore DIREITA de temp1
SOLUÇÃO: Precisa de duas rotações

TRANSFORMAÇÃO:
1. temp2 = temp1.getDir()
   - Pega o filho direito de temp1
   
2. PRIMEIRA ROTAÇÃO (esquerda em temp1):
   temp1.setDir(temp2.getEsq())
   temp2.setEsq(temp1)
   
3. SEGUNDA ROTAÇÃO (direita em no):
   no.setEsq(temp2.getDir())
   temp2.setDir(no)
   
4. AJUSTE DE FB de acordo com FB de temp2:
   Se temp2.FB == -1:
     no.FB = 1
     temp1.FB = 0
   Se temp2.FB == 1:
     no.FB = 0
     temp1.FB = -1
   Se temp2.FB == 0:
     no.FB = 0
     temp1.FB = 0
   
5. temp2.setFatorBalanceamento(0)
6. no = temp2

RESULTADO: temp2 vira nova raiz
```

**Visualização Completa:**

```
ORIGINAL:
      5 (no, FB=-2)
     /
    2 (temp1, FB=+1)
     \
      4 (temp2)
     /
    3

Problema: Forma de "cotovelo"

PRIMEIRA ROTAÇÃO (esquerda em temp1):
      5 (no)
     /
    4 (temp2)
   /
  2 (temp1)
   \
    3

SEGUNDA ROTAÇÃO (direita em no):
      4 (temp2)
     / \
    2   5
     \
      3

AJUSTE DE FB:
Todas as subárvores têm altura 1 ou 2
FB de todos = 0

FINAL:
      4 (FB=0)
     / \
    2   5 (ambos FB=0)
     \
      3
```

---

#### Método: `rotacaoEsquerda(NoAvl no)`

**Propósito:** Corrigir desbalanceamento à direita

**Casos:**

1. **Rotação Simples à Esquerda:** temp1.getFatorBalanceamento() == 1
2. **Rotação Dupla à Esquerda:** temp1.getFatorBalanceamento() == -1

**Fluxo:** Espelhamento simétrico de rotacaoDireita

---

##### Rotação Simples à Esquerda

```
ANTES:
  no (FB=+2)
    \
   temp1 (FB=+1)
      \
       A

TRANSFORMAÇÃO:
1. no.setDir(temp1.getEsq())
2. temp1.setEsq(no)
3. no.FB = 0, temp1.FB = 0
4. no = temp1

DEPOIS:
    temp1
    /    \
   no     A
```

---

##### Rotação Dupla à Esquerda

```
ANTES:
  no (FB=+2)
    \
   temp1 (FB=-1)
    /
  temp2

TRANSFORMAÇÃO:
1. temp2 = temp1.getEsq()
2. Rotação direita em temp1
3. Rotação esquerda em no
4. Ajusta FB
5. no = temp2

DEPOIS:
    temp2
    /    \
   no   temp1
```

---

#### Método: `buscarTodasReservas(String registroBusca)`

**Estratégia:** Busca binária + busca exaustiva para duplicatas

**Fluxo de Execução:**

```
1. Cria lista de resultados
2. Chama buscarTodasReservas(registroBusca.trim(), raiz, resultados)
3. RETORNA resultados
```

---

#### Método: `buscarTodasReservas(String registroBusca, NoAvl no, List<Reserva> resultados)` (recursivo)

**Fluxo Detalhado:**

```
CASO BASE:
  Se no == null:
    RETORNA

PROCESSO:
1. nomeBusca = registroBusca
2. nomeNo = no.getReserva().getNome()
3. comparacaoNome = nomeBusca.compareTo(nomeNo)

4. NAVEGAÇÃO:
   a) Se comparacaoNome < 0:
      - buscarTodasReservas(registroBusca, no.getEsq(), resultados)
      - Busca à esquerda
   
   b) Se comparacaoNome > 0:
      - buscarTodasReservas(registroBusca, no.getDir(), resultados)
      - Busca à direita
   
   c) Se comparacaoNome == 0 (ENCONTROU):
      - buscarNomesIguais(registroBusca, no.getEsq(), resultados)
        * Busca duplicatas à esquerda
      - resultados.add(no.getReserva())
        * Adiciona o nó atual
      - buscarNomesIguais(registroBusca, no.getDir(), resultados)
        * Busca duplicatas à direita
```

---

#### Método: `buscarNomesIguais(String registroBusca, NoAvl no, List<Reserva> resultados)`

**Propósito:** Encontrar TODAS as ocorrências de um nome em uma subárvore

**Fluxo Detalhado:**

```
CASO BASE:
  Se no == null:
    RETORNA

PROCESSO:
1. nomeBusca = registroBusca
2. nomeNo = no.getReserva().getNome()

3. PODA:
   Se nomeNo < nomeBusca:
     RETORNA (não há mais ocorrências possíveis)

4. BUSCA EXAUSTIVA:
   a) buscarNomesIguais(registroBusca, no.getEsq(), resultados)
      - Recursivamente busca à esquerda
   
   b) Se nomeNo == nomeBusca:
      - resultados.add(no.getReserva())
      - Adiciona se for igual
   
   c) buscarNomesIguais(registroBusca, no.getDir(), resultados)
      - Recursivamente busca à direita
```

**Por que esse método é necessário?**

Quando encontramos um nó com o nome procurado, podem existir duplicatas:
- À esquerda: nomes iguais mas com códigos menores
- À direita: nomes iguais mas com códigos maiores

**Exemplo:**

```
Árvore AVL:
        CARLOS-002
       /          \
  ANA-001      JOSE-002
              /        \
         JOSE-001    MARIA-001
                          \
                        MARIA-002

Busca por "MARIA":
1. buscarTodasReservas encontra MARIA-001
2. Chama buscarNomesIguais na subárvore direita de MARIA-001
3. Encontra MARIA-002
4. Resultado: [MARIA-001, MARIA-002]
```

**Diferença entre os dois métodos de busca:**

| Método | Navegação | Propósito |
|--------|-----------|-----------|
| `buscarTodasReservas` | Binária (O(log n)) | Encontrar o primeiro nó |
| `buscarNomesIguais` | Exaustiva (O(n)) | Encontrar todas as duplicatas |

---

### Tabela Hash Encadeada

**Arquivos:** `TabelaHashEncadeada.java`, `MainHashing.java`

A Tabela Hash é uma estrutura de dados que permite acesso rápido (O(1) médio) através de uma **função hash** que mapeia chaves para índices de um array.

**Tratamento de Colisões:** Encadeamento
- Cada posição do array contém uma **lista** de elementos
- Elementos com mesmo hash são armazenados na mesma lista

---

#### Atributos da Classe

```java
private final int M              // Tamanho da tabela (número primo)
private List<Reserva>[] tabela  // Array de listas
```

---

#### Construtor: `TabelaHashEncadeada(int size)`

**Fluxo de Execução:**

```
1. M = proximoPrim(size)
   - Calcula próximo número primo >= size
   - Números primos reduzem colisões
   
2. tabela = new ArrayList[M]
   - Cria array de listas (cast necessário)
   
3. Para i de 0 até M-1:
   - tabela[i] = new ArrayList<>()
   - Inicializa cada lista vazia
```

**Por que tamanho primo?**
- Distribui melhor os valores no hash
- Reduz padrões de colisão
- Melhor desempenho da função hash

---

#### Método: `proximoPrim(int size)`

**Fluxo de Execução:**

```
1. tamanhoFinal = size

2. Se tamanhoFinal é PAR:
   - tamanhoFinal++
   - Pula para próximo ímpar

3. Loop infinito:
   a) Se isPrime(tamanhoFinal):
      - RETORNA tamanhoFinal
   b) tamanhoFinal += 2
      - Pula para próximo ímpar
```

**Por que pular números pares?**
- Números pares (exceto 2) nunca são primos
- Economiza verificações desnecessárias

---

#### Método: `isPrime(int n)`

**Algoritmo Otimizado de Teste de Primalidade**

**Fluxo de Execução:**

```
1. CASOS TRIVIAIS:
   Se n <= 1: RETORNA false
   Se n <= 3: RETORNA true (2 e 3 são primos)

2. DIVISIBILIDADE POR 2 e 3:
   Se (n % 2 == 0) OU (n % 3 == 0):
     RETORNA false

3. LOOP OTIMIZADO:
   Para i de 5 até √n, incremento de 6:
     Se (n % i == 0) OU (n % (i+2) == 0):
       RETORNA false
   
4. RETORNA true (é primo)
```

**Por que incremento de 6?**

Todos os primos > 3 têm a forma **6k±1**:
- 5 = 6×1 - 1
- 7 = 6×1 + 1
- 11 = 6×2 - 1
- 13 = 6×2 + 1
- ...

O loop verifica i (6k-1) e i+2 (6k+1), cobrindo todos os candidatos a primo.

**Exemplo:**

```
isPrime(17):
1. 17 > 3: passa
2. 17 % 2 != 0, 17 % 3 != 0: passa
3. Loop: i=5
   - 17 % 5 = 2 (não divisível)
   - 17 % 7 = 3 (não divisível)
   - i=11: 11² = 121 > 17, para o loop
4. RETORNA true

isPrime(15):
1. 15 > 3: passa
2. 15 % 2 != 0: passa
3. 15 % 3 = 0: DIVISÍVEL
4. RETORNA false
```

---

#### Método: `hashFunction(String chave)`

**Algoritmo de Hash Polinomial**

**Fluxo de Execução:**

```
ENTRADA: chave (nome da pessoa)
SAÍDA: índice entre 0 e M-1

ALGORITMO:
1. hash = 0
2. a = 31 (fator multiplicador primo)

3. Para cada caractere c em chave:
   hash = (hash * a + c) % M
   
   Onde c é o valor Unicode do caractere

4. NORMALIZAÇÃO:
   Se hash < 0:
     hash = hash + M
   
5. RETORNA hash
```

**Explicação do Algoritmo:**

```
Exemplo: chave = "ANA", M = 11

Caractere 'A' (Unicode 65):
  hash = (0 * 31 + 65) % 11
       = 65 % 11
       = 10

Caractere 'N' (Unicode 78):
  hash = (10 * 31 + 78) % 11
       = (310 + 78) % 11
       = 388 % 11
       = 3

Caractere 'A' (Unicode 65):
  hash = (3 * 31 + 65) % 11
       = (93 + 65) % 11
       = 158 % 11
       = 4

RESULTADO: índice = 4
```

**Por que funciona bem?**

1. **Fator 31:**
   - Primo (reduz colisões)
   - Pode ser otimizado: `31 * i == (i << 5) - i`

2. **Módulo em cada passo:**
   - Evita overflow de inteiros
   - Mantém hash dentro do range

3. **Ponderação posicional:**
   - Cada posição tem peso diferente
   - "ANA" != "NAA" (mesmos caracteres, hash diferente)

**Propriedades importantes:**

- **Determinístico:** Mesma entrada → mesmo hash
- **Distribuição uniforme:** Espalha bem as chaves
- **Rápido:** O(n) onde n = tamanho da string

---

#### Método: `inserir(Reserva registro)`

**Fluxo de Execução:**

```
1. Extrai nome do registro:
   nome = registro.getNome()

2. Calcula índice:
   indice = hashFunction(nome)

3. Insere na lista correspondente:
   tabela[indice].add(registro)
   
COMPLEXIDADE: O(1) - acesso direto ao índice
```

**Exemplo:**

```
Tabela com M=5:
índice 0: []
índice 1: []
índice 2: []
índice 3: []
índice 4: []

Inserir "CARLOS-001":
  hash("CARLOS") = 2
  tabela[2].add("CARLOS-001")

Inserir "CARLOS-002":
  hash("CARLOS") = 2 (mesmo hash!)
  tabela[2].add("CARLOS-002")

Resultado:
índice 0: []
índice 1: []
índice 2: [CARLOS-001, CARLOS-002]  ← Encadeamento
índice 3: []
índice 4: []
```

---

#### Método: `buscarTodasReservas(String nomeBusca)`

**Fluxo de Execução:**

```
1. Normaliza chave:
   nomeChave = nomeBusca.trim()

2. Calcula índice:
   indice = hashFunction(nomeChave)

3. Obtém lista (bucket):
   bucket = tabela[indice]

4. Cria lista de resultados vazia

5. Para cada registro em bucket:
   a) nomeDoRegistro = registro.getNome()
   b) Se nomeDoRegistro == nomeChave:
      - resultados.add(registro)

6. RETORNA resultados

COMPLEXIDADE:
  - Melhor caso: O(1) - sem colisões
  - Pior caso: O(n) - todas as chaves colidem
  - Caso médio: O(1 + α) onde α = fator de carga
```

**Exemplo Detalhado:**

```
Tabela:
índice 0: []
índice 1: [JOSE-001, MARIA-001]
índice 2: [CARLOS-001, CARLOS-002, ANA-001]
índice 3: []
índice 4: [PEDRO-001]

Busca por "CARLOS":
1. hash("CARLOS") = 2
2. bucket = tabela[2]
   = [CARLOS-001, CARLOS-002, ANA-001]
3. Itera no bucket:
   - CARLOS-001: nome == "CARLOS" → ADICIONA
   - CARLOS-002: nome == "CARLOS" → ADICIONA
   - ANA-001: nome != "CARLOS" → IGNORA
4. Resultado: [CARLOS-001, CARLOS-002]

Busca por "JOSE":
1. hash("JOSE") = 1
2. bucket = tabela[1]
   = [JOSE-001, MARIA-001]
3. Itera no bucket:
   - JOSE-001: nome == "JOSE" → ADICIONA
   - MARIA-001: nome != "JOSE" → IGNORA
4. Resultado: [JOSE-001]
```

**Por que precisamos checar o nome no bucket?**
- **Colisões:** Nomes diferentes podem ter mesmo hash
- **Precisão:** Queremos APENAS o nome exato
- **Segurança:** Evita falsos positivos

**Fator de Carga (α):**
```
α = n / M

Onde:
  n = número total de elementos
  M = tamanho da tabela

Quanto maior α, mais colisões (lista mais longa)
Ideal: α < 0.75
```

---

## Fluxo Geral dos Programas Main

Todos os programas Main seguem um padrão similar:

### Programas de Ordenação (HeapSort, QuickSort, QuickDireta)

```
1. SETUP:
   - Define diretório de entrada
   - Lê nomes dos arquivos .txt disponíveis
   - Define diretório de saída

2. PARA CADA ARQUIVO:
   a) PREPARAÇÃO:
      - Monta caminho completo
      - Extrai informações do nome do arquivo
      - Cria nome do arquivo de saída
      - Cria diretório de saída se necessário
   
   b) EXECUÇÃO (5 vezes):
      - Limpa a lista
      - Inicia contagem de tempo
      - Lê arquivo de entrada
      - Aplica algoritmo de ordenação
      - Para contagem de tempo
      - Acumula tempo
      - Armazena resultado da última execução
   
   c) RESULTADO:
      - Calcula tempo médio
      - Salva lista ordenada em arquivo
      - Exibe estatísticas

3. FIM
```

---

### Programas de Pesquisa (ABB, AVL, Hashing)

```
1. SETUP:
   - Define diretório de entrada
   - Lê nomes dos arquivos de reservas
   - Lê arquivo com nomes para buscar
   - Define diretório de saída

2. PARA CADA ARQUIVO DE RESERVAS:
   a) PREPARAÇÃO:
      - Monta caminho completo
      - Formata nome do arquivo de saída
   
   b) EXECUÇÃO (5 vezes):
      - Lê arquivo de reservas
      - Constrói estrutura de dados (ABB/AVL/Hash)
      - Insere/balanceia elementos
      - Para cada nome na lista de busca:
        * Pesquisa na estrutura
        * Armazena resultados em Map
      - Mede tempo total
      - Salva resultado da última execução
   
   c) RESULTADO:
      - Calcula tempo médio
      - Salva relatório formatado
      - Exibe estatísticas

3. FIM
```

---

## Comparação de Complexidades

### Ordenação

| Algoritmo | Melhor Caso | Caso Médio | Pior Caso | Espaço | Estável |
|-----------|-------------|------------|-----------|--------|---------|
| **HeapSort** | O(n log n) | O(n log n) | O(n log n) | O(1) | Não |
| **QuickSort** | O(n log n) | O(n log n) | O(n²) | O(log n) | Não |
| **QuickDireta** | O(n log n) | O(n log n) | O(n²) | O(log n) | Não |

**Observações:**
- HeapSort: Sempre O(n log n), mas constantes maiores
- QuickSort: Mais rápido na prática, mas pior caso ruim
- QuickDireta: Otimização para datasets reais com subvetores pequenos

---

### Pesquisa

| Estrutura | Busca | Inserção | Espaço | Balanceamento |
|-----------|-------|----------|--------|---------------|
| **ABB** | O(n)* | O(n)* | O(n) | Manual |
| **AVL** | O(log n) | O(log n) | O(n) | Automático |
| **Hash** | O(1)† | O(1)† | O(n+m) | N/A |

_* Pior caso quando árvore degena para lista_  
_† Caso médio com fator de carga adequado_

**Observações:**
- ABB: Simples, mas precisa balanceamento manual
- AVL: Garante O(log n), mas mais complexa
- Hash: Mais rápida para busca exata, não mantém ordem

---

## Dicas de Estudo

### Para Ordenação:

1. **Visualize o processo:**
   - Desenhe árvores para HeapSort
   - Trace execução do QuickSort passo a passo
   - Monte exemplos pequenos (5-10 elementos)

2. **Entenda as invariantes:**
   - HeapSort: Propriedade de heap mantida
   - QuickSort: Partição correta do pivô

3. **Compare eficiências:**
   - Execute com diferentes tamanhos
   - Observe os tempos médios nos resultados

### Para Pesquisa:

1. **Árvores:**
   - Desenhe inserções passo a passo
   - Pratique rotações AVL no papel
   - Identifique casos de rotação simples vs dupla

2. **Hash:**
   - Calcule hash de vários nomes manualmente
   - Identifique colisões
   - Entenda distribuição

3. **Comparações:**
   - Quando usar cada estrutura?
   - Trade-offs de cada abordagem

---

## Exercícios Sugeridos

1. **Modificações:**
   - Implemente QuickSort com pivô aleatório
   - Adicione remoção na AVL
   - Experimente diferentes funções hash

2. **Análises:**
   - Compare tempos reais das implementações
   - Meça colisões na tabela hash
   - Verifique altura das árvores após inserções

3. **Otimizações:**
   - Implemente HeapSort in-place
   - Adicione cache ao hash
   - Use iteração em vez de recursão onde possível

---

**Fim do Documento de Estudo**

---

*Criado para auxiliar no estudo dos algoritmos de pesquisa e ordenação implementados no trabalho.*
