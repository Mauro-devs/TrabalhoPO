# 📚 Documentação do Trabalho - Estruturas de Dados e Algoritmos

## 📋 Índice
1. [Visão Geral do Projeto](#visão-geral-do-projeto)
2. [Algoritmos de Ordenação](#algoritmos-de-ordenação)
3. [Estruturas de Dados para Pesquisa](#estruturas-de-dados-para-pesquisa)
4. [Análise Comparativa](#análise-comparativa)
5. [Conclusões](#conclusões)

---

## 🎯 Visão Geral do Projeto

Este projeto implementa e compara diferentes **algoritmos de ordenação** e **estruturas de dados** para gerenciamento de reservas de voos. O objetivo é analisar o desempenho de cada abordagem em termos de tempo de execução para inserção e busca de dados.

### 📊 Estruturas Implementadas

#### **Algoritmos de Ordenação:**
1. QuickSort Clássico
2. QuickSort com Inserção Direta (híbrido)
3. HeapSort

#### **Estruturas de Dados para Pesquisa:**
1. Árvore Binária de Busca (ABB) Balanceada
2. Árvore AVL (Auto-balanceada)
3. Tabela Hash com Encadeamento

---

## 🔄 Algoritmos de Ordenação

### 1. 📌 QuickSort Clássico

#### **O que faz:**
Algoritmo de ordenação baseado no paradigma **dividir para conquistar**. Escolhe um elemento pivô e particiona o array em dois sub-arrays: elementos menores que o pivô à esquerda e maiores à direita.

#### **Como funciona:**
```
1. Escolhe o elemento do meio como pivô
2. Particiona o array em torno do pivô
3. Recursivamente ordena as partições esquerda e direita
4. Compara registros primeiro por NOME, depois por CÓDIGO
```

#### **✅ Pontos Fortes da Implementação:**
- **Usa ArrayList**: Fácil manipulação com `list.get()` e `list.set()` - código limpo
- **Comparação robusta**: Métodos `comparaMenor()` e `comparaMaior()` separam lógica de comparação
- **Pivô do meio**: Escolha do elemento médio `(i + j) / 2` evita pior caso em dados ordenados
- **Medição precisa**: 5 execuções e média de tempo garante resultado confiável

#### **❌ Pontos Fracos da Implementação:**
- **Muitas comparações de String**: Extrai nome a cada comparação com `getNomeParaComparacao()`
- **Variável `nomeI` não usada**: Linhas 85-91 criam variável que não é utilizada
- **Recursão sem limite**: Pode causar StackOverflowError em listas muito grandes
- **Leitura incluída no tempo**: Mede `lerArquivo()` + ordenação juntos (linha 49-54)

#### **🎯 Quando usar:**
- Grandes volumes de dados desordenados
- Quando a ordenação in-place é importante
- Dados com boa distribuição aleatória

---

### 2. 📌 QuickSort com Inserção Direta (Híbrido)

#### **O que faz:**
Versão otimizada do QuickSort que **muda de estratégia** quando a partição fica pequena (≤ 20 elementos). Para partições pequenas, usa **Inserção Direta** ao invés de continuar com QuickSort.

#### **Como funciona:**
```
1. Se a sublista tem ≤ 20 elementos → usa Inserção Direta
2. Caso contrário → usa QuickSort normal
3. Inserção Direta é mais rápida para poucos elementos
```

#### **✅ Pontos Fortes da Implementação:**
- **Threshold fixo de 20**: Linha 169 - valor bem escolhido para pequenas partições
- **Método `insercaoDireta()` separado**: Código modular e fácil de testar (linhas 146-161)
- **Reaproveitamento de código**: Usa os mesmos métodos de comparação do QuickSort
- **Otimização inteligente**: Evita recursão desnecessária em sublistas pequenas

#### **❌ Pontos Fracos da Implementação:**
- **Threshold hardcoded**: Valor 20 fixo não se adapta ao tamanho do dataset
- **Duplicação de lógica**: Métodos de comparação idênticos ao QuickSort puro
- **Mesma ineficiência**: Também extrai nome repetidamente nas comparações
- **Sem análise de performance**: Não compara threshold 10 vs 20 vs 30

#### **🎯 Quando usar:**
- Quando o QuickSort já é usado, mas quer otimizar
- Dados com muitas sublistas pequenas
- Performance crítica em produção

---

### 3. 📌 HeapSort

#### **O que faz:**
Algoritmo de ordenação baseado na estrutura de **Heap** (árvore binária completa). Transforma o array em um Max-Heap e depois extrai elementos do topo repetidamente.

#### **Como funciona:**
```
1. Constrói um Max-Heap a partir do array
2. Move o maior elemento (raiz) para o final
3. Reconstrói o heap com os elementos restantes
4. Repete até ordenar tudo
```

#### **✅ Pontos Fortes da Implementação:**
- **Método `refazHeap()` completo**: Linhas 143-192 - implementação correta do heapify
- **Comparação dupla**: Primeiro por nome, depois por código (linhas 148-189)
- **Constrói heap corretamente**: Loop de baixo para cima (linha 149) - eficiente
- **Sem recursão**: Implementação iterativa elimina risco de stack overflow

#### **❌ Pontos Fracos da Implementação:**
- **Código muito verboso**: Método `refazHeap()` tem 50 linhas - difícil de manter
- **Múltiplas extrações de string**: `getNomeParaComparacao()` chamado 4x no mesmo loop
- **Variáveis mal nomeadas**: `mF` (maiorFilho) e `equals` pouco descritivos
- **Lógica repetida**: Comparação nome/código duplicada 2 vezes (linhas 147-189)

#### **🎯 Quando usar:**
- Quando o **pior caso** precisa ser garantido
- Sistemas de tempo real
- Memória limitada (in-place é essencial)
- Quando não pode haver stack overflow

---

## 🌲 Estruturas de Dados para Pesquisa

### 1. 📌 Árvore Binária de Busca (ABB) Balanceada

#### **O que faz:**
Estrutura de árvore onde cada nó tem no máximo dois filhos. Os valores à esquerda são menores e à direita são maiores. Após inserir todos os elementos, a árvore é **balanceada** usando o algoritmo DSW.

#### **Como funciona:**
```
1. INSERÇÃO:
   - Compara o novo elemento com a raiz
   - Se menor → vai para esquerda
   - Se maior → vai para direita
   - Repete recursivamente

2. BALANCEAMENTO (DSW):
   - Transforma a árvore em uma "espinha" (lista ligada)
   - Reorganiza em árvore balanceada perfeita
   - Garante altura mínima

3. BUSCA:
   - Começa na raiz
   - Compara e decide: esquerda ou direita
   - Repete até encontrar ou chegar em null
```

#### **✅ Pontos Fortes da Implementação:**
- **Algoritmo DSW profissional**: Balanceamento correto em O(n) após inserções
- **Proteção contra StackOverflow**: Linha 57 - limite de profundidade MAX_PROFUNDIDADE = 100.000
- **Tratamento de erros**: Try-catch na inserção (linhas 40-46) com mensagens claras
- **Busca otimizada**: Método `buscarTodasReservas()` encontra todos os nomes duplicados

#### **❌ Pontos Fracos da Implementação:**
- **Inserção O(n) no pior caso**: Dados ordenados viram lista antes de balancear
- **Balanceamento custoso**: DSW executa em O(n) - lento para grandes volumes
- **Sem rebalanceamento automático**: Novas inserções após balanceamento desbalanceiam
- **Comparação de registros complexa**: Método `compararRegistros()` com muitas verificações

#### **🎯 Quando usar:**
- Dados inseridos de uma vez só e depois só consultados
- Quando AVL é complexo demais
- Aplicações com poucas mudanças nos dados

---

### 2. 📌 Árvore AVL (Auto-balanceada)

#### **O que faz:**
Árvore binária de busca que **se balanceia automaticamente** a cada inserção. Mantém um fator de balanceamento em cada nó e faz rotações quando necessário.

#### **Como funciona:**
```
1. INSERÇÃO:
   - Insere como ABB normal
   - Atualiza fatores de balanceamento no caminho
   - Se desbalancear (fator = ±2) → faz rotações

2. ROTAÇÕES:
   - Simples à Direita (LL)
   - Simples à Esquerda (RR)
   - Dupla Esquerda-Direita (LR)
   - Dupla Direita-Esquerda (RL)

3. BUSCA:
   - Igual à ABB
   - Sempre O(log n) garantido!
```

#### **✅ Pontos Fortes da Implementação:**
- **Rotações completas**: 4 tipos implementados (LL, RR, LR, RL) nas linhas 167-276
- **Fator de balanceamento no nó**: Atributo `fatorBalanceamento` facilita manutenção
- **Inserção auto-balanceada**: Cada inserção ajusta automaticamente a árvore
- **Busca múltipla eficiente**: `buscarTodasReservas()` encontra duplicatas em O(log n)

#### **❌ Pontos Fracos da Implementação:**
- **Código das rotações complexo**: Linhas 220-276 difíceis de entender e manter
- **Muitas variáveis temporárias**: `temp1`, `temp2` em cada rotação aumenta confusão
- **Sem validação de entrada**: `inserir()` não verifica null ou string vazia
- **Comparação custosa**: `compararRegistros()` chama `isRegistroCompleto()` 2 vezes

#### **🎯 Quando usar:**
- **Muitas buscas**: Mais consultas do que inserções
- Dados dinâmicos com inserções/remoções frequentes
- Quando busca rápida é crítica
- Performance previsível é necessária

---

### 3. 📌 Tabela Hash com Encadeamento

#### **O que faz:**
Estrutura que usa uma **função hash** para calcular o índice onde armazenar cada elemento. Colisões (elementos no mesmo índice) são resolvidas com **listas encadeadas**.

#### **Como funciona:**
```
1. HASH FUNCTION:
   - Pega o NOME do registro
   - Calcula: hashCode() % tamanho_tabela
   - Resultado = índice na tabela

2. INSERÇÃO:
   - Calcula hash do nome
   - Vai no índice calculado
   - Adiciona na lista encadeada dessa posição

3. BUSCA:
   - Calcula hash do nome procurado
   - Vai direto no índice
   - Percorre a lista encadeada daquele índice
```

#### **✅ Pontos Fortes da Implementação:**
- **Implementação manual pura**: Não usa HashMap do Java - código educacional
- **Tamanho primo**: M = 10.007 (linha 15) - reduz colisões com módulo
- **Função hash simples**: Soma de caracteres (linhas 35-47) - rápida de calcular
- **Busca exata eficiente**: `buscarTodasReservas()` percorre só um bucket

#### **❌ Pontos Fracos da Implementação:**
- **Função hash fraca**: Soma de caracteres gera muitas colisões (ex: "Ana" e "Naa")
- **Tamanho fixo**: M = 10.007 não se adapta ao volume de dados
- **Desperdício de memória**: 10.007 listas criadas, maioria vazia
- **❌ BUG CRÍTICO**: MainHashing mede inserção+pesquisa como "tempo de pesquisa" (linha 104)
- **Sem rehashing**: Tabela não cresce quando fica cheia - performance degrada

#### **🎯 Quando usar:**
- **Busca por chave exata**: "Buscar NOME = João"
- Grandes volumes de dados
- Inserções e buscas frequentes
- Ordem não importa

---

## 📊 Análise Comparativa

### **Ordenação:**

| Algoritmo | Melhor Caso | Caso Médio | Pior Caso | Memória | Estável |
|-----------|-------------|------------|-----------|---------|---------|
| **QuickSort** | O(n log n) | O(n log n) | O(n²) | O(log n) | ❌ Não |
| **QuickSort + Inserção** | O(n log n) | O(n log n) | O(n²) | O(log n) | ❌ Não |
| **HeapSort** | O(n log n) | O(n log n) | O(n log n) | O(1) | ❌ Não |

#### **🏆 Vencedor por Critério:**
- **Mais rápido na prática**: QuickSort + Inserção Direta
- **Mais seguro (pior caso)**: HeapSort
- **Menos memória**: HeapSort (in-place)

---

### **Estruturas de Pesquisa:**

| Estrutura | Inserção | Busca | Memória | Balanceamento |
|-----------|----------|-------|---------|---------------|
| **ABB Balanceada** | O(n) + O(n) bal | O(log n) | Baixa | Manual |
| **AVL** | O(log n) | O(log n) | Média | Automático |
| **Hash** | O(1) médio | O(1) médio | Alta | N/A |

#### **🏆 Vencedor por Critério:**
- **Busca mais rápida**: Hash Table
- **Mais balanceada**: AVL
- **Mais simples**: ABB
- **Menos memória**: ABB/AVL

---

## 🎯 Conclusões

### **Para Ordenação:**

#### **Use QuickSort Clássico quando:**
- Dados aleatórios/bem distribuídos
- Precisa de velocidade média
- Memória é importante

#### **Use QuickSort + Inserção quando:**
- Quer máxima performance
- Tem muitas sublistas pequenas
- Pode investir em otimização

#### **Use HeapSort quando:**
- **Pior caso não pode ser lento**
- Sistema de tempo real
- Memória é MUITO limitada

---

### **Para Pesquisa:**

#### **Use ABB Balanceada quando:**
- Insere todos os dados de uma vez
- Depois só consulta
- Quer simplicidade

#### **Use AVL quando:**
- Dados mudam frequentemente
- Busca rápida é CRÍTICA
- Pode pagar o custo de rotações

#### **Use Hash Table quando:**
- **VELOCIDADE máxima é essencial**
- Busca por chave exata
- Ordem não importa
- Tem memória disponível

---

## 📈 Recomendações Práticas

### **Sistema de Reservas de Voos (seu caso):**

**Melhor combinação:**
1. **Ordenação**: QuickSort + Inserção Direta
   - Processa lotes de reservas rapidamente
   
2. **Pesquisa**: Hash Table
   - Busca por nome é instantânea
   - Ideal para consultas frequentes

**Alternativa segura:**
1. **Ordenação**: HeapSort
   - Garantia de tempo (importante para sistemas críticos)
   
2. **Pesquisa**: AVL
   - Balanceamento automático
   - Buscas sempre rápidas

---

## 🔧 Observações Técnicas

### **Critérios de Comparação:**
1. **Primeiro por NOME** (alfabética)
2. **Depois por CÓDIGO** (numérica) - para nomes iguais

### **Métricas Medidas:**
- ⏱️ Tempo de **inserção/ordenação**
- ⏱️ Tempo de **pesquisa**
- 📊 Média de **5 execuções**

### **Estrutura dos Dados:**
```
Formato: CÓDIGO;NOME;VOO;DATA;ASSENTO
Exemplo: 12345;João Silva;LA4567;2024-12-25;12A
```

---

## 🎓 Aprendizados

### **Trade-offs importantes:**
1. **Velocidade vs Garantias**: QuickSort é rápido, HeapSort é garantido
2. **Simplicidade vs Performance**: ABB é simples, AVL é rápida
3. **Memória vs Velocidade**: Hash usa mais memória, mas é muito rápido

### **Na prática:**
- **Não existe "melhor"**: Depende do contexto
- **Combine estratégias**: QuickSort + Hash pode ser ótimo
- **Meça sempre**: Teoria ≠ Prática

---

## 📝 Referências

- **Algoritmos de Ordenação**: Cormen et al. - Introduction to Algorithms
- **AVL**: Adelson-Velsky e Landis (1962)
- **Hash Tables**: Knuth - The Art of Computer Programming
- **DSW Balanceamento**: Day-Stout-Warren Algorithm

---

**Autor**: @thisdev-davi  
**Data**: Novembro 2024  
**Disciplina**: Estruturas de Dados e Algoritmos  
**Objetivo**: Análise Comparativa de Desempenho

---

## 🐛 Issues Conhecidos

### ⚠️ **MainHashing.java:**
- **Problema**: Tempo de pesquisa está medindo inserção + pesquisa
- **Linha 104**: Usa `tempoInicialInsercao` em vez de `tempoInicialPesquisa`
- **Impacto**: Tempo de pesquisa reportado está ~6x maior que o real
- **Correção necessária**: Adicionar cronômetro separado para pesquisa

---

> 💡 **Dica Final**: O melhor algoritmo/estrutura é aquele que resolve **seu problema específico** da melhor forma. Sempre meça e compare no seu cenário real!
