public class HeapManager {
  private static final int NULL = -1;
  private int[] memory;
  private int freeStart;
  /**
  * Construtor do Heap
  * @param initialMemory memória a ser gerenciada pelo heap.
  */
  public HeapManager(int[] initialMemory) {
    this.memory = initialMemory;
    this.memory[0] = memory.length;
    this.memory[1] = NULL;
    freeStart = 0;
  }
  /**
  * Aloca um bloco e retorna seu endereço.
  *
  * @param n Tamanho do bloco a ser alocado
  * @return endereço do bloco alocado
  * @throws OutOfMemoryError se não há bloco grande o
  * suficiente para alocar espaço.
  */
  public int allocate(int n) {
    // tamanho real a ser alocado
    int size = n + 1;
    // busca primeiro bloco para ser alocado
    int p = this.freeStart;
    int previousP = NULL;
    int bestFit = p;
    int bestFitPrevious = NULL;
    while (p != NULL) {
      if(this.memory[p] == size){
        bestFit = p;
        bestFitPrevious = previousP;
        break;
      }
      if(this.memory[p] > size){
        if((this.memory[p] - size) < (this.memory[bestFit] - size)){
          bestFit = p;
          bestFitPrevious = previousP;
        }          
      }
      previousP = p;
      p = this.memory[p+1];
    }
    p = bestFit;
    previousP = bestFitPrevious;
    // se não encontrar, lança exceção
    if (p == NULL) throw new OutOfMemoryError();
    int nextFree = this.memory[p+1];
    
    // Se bloco possuir tamanho maior do que onecessário,
    // ocupa o início do bloco e retorna o restante como
    // parte liberada da memória.
    int remaining = this.memory[p] - size;
    if (remaining > 1) {
      // ocupa a primeira parte do bloco
      this.memory[p] = size;
      // preenche dados do bloco livre restante
      nextFree = p + size;
      this.memory[nextFree] = remaining;
      this.memory[nextFree+1] = this.memory[p+1];
    }
    // Atualiza próximo bloco livre da lista
    if (previousP == NULL){
      this.freeStart = nextFree;
    }
    else{
      this.memory[previousP + 1] = nextFree;
    }

    return p+1;
  }

  public void deallocate(int contentAddress) {
    int blockAddress = contentAddress - 1;
    // Realiza busca para verificar se existe bloco
    // livre antes ou depois do bloco a ser desalocado
    int p = this.freeStart;
    int previousP = NULL;
    while(p != NULL & p < blockAddress) {
      previousP = p;
      p = this.memory[p+1];
    }
    // se adjacente estiver logo após, faz
    // a fusão entre os dois blocos
    if(blockAddress + this.memory[blockAddress] == p)
    {
      this.memory[blockAddress] += this.memory[p];
      p = this.memory[p+1];
    }
    // Nosso bloco será liberado primeiro
    if(previousP == NULL) {
      this.freeStart = blockAddress;
      this.memory[blockAddress+1] = p;
    // Se bloco anterior é livre, fazer a fusão
    } else if (previousP + this.memory[previousP] == blockAddress) {
      this.memory[previousP] += memory[blockAddress];
      // Não há fusão a ser feita
    } else {
      this.memory[previousP+1] = blockAddress;
      this.memory[blockAddress+1] = p;
    }
  }

  public static void main(String[] args) {
    HeapManager mm = new HeapManager(new int[30]);

    int a = mm.allocate(14); // usa 15
    int b = mm.allocate(1);  // usa 2
    int c = mm.allocate(5);  // usa 6
    int d = mm.allocate(1);  // usa 2

    mm.deallocate(a);
    mm.deallocate(c);

    int e = mm.allocate(4);
    int f = mm.allocate(13);

  }
}
