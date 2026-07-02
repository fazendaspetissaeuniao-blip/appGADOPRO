package com.example.data

import kotlinx.coroutines.flow.Flow

class GadoProRepository(private val dao: GadoProDao) {

    // Flows for general data
    val fazendas: Flow<List<Fazenda>> = dao.getFazendas()
    val pastos: Flow<List<Pasto>> = dao.getPastos()
    val animais: Flow<List<Animal>> = dao.getAnimais()
    val categorias: Flow<List<Categoria>> = dao.getCategorias()
    val pesagens: Flow<List<PesagemAnimal>> = dao.getPesagens()
    val movimentacoes: Flow<List<MovimentacaoAnimal>> = dao.getMovimentacoes()
    val nascimentos: Flow<List<Nascimento>> = dao.getNascimentos()
    val reproducoes: Flow<List<ReproducaoAcasalamento>> = dao.getReproducoes()
    val sanidades: Flow<List<SanidadeMedicamento>> = dao.getSanidades()
    val iatfs: Flow<List<ProtocoloIATF>> = dao.getProtocolosIATF()

    // Query specific methods
    fun getAnimalBySigla(sigla: String): Flow<Animal?> = dao.getAnimalBySigla(sigla)
    
    suspend fun getAnimalBySiglaSync(sigla: String): Animal? = dao.getAnimalBySiglaSync(sigla)

    fun getPesagensForAnimal(sigla: String): Flow<List<PesagemAnimal>> = dao.getPesagensForAnimal(sigla)

    fun getMovimentacoesForAnimal(sigla: String): Flow<List<MovimentacaoAnimal>> = dao.getMovimentacoesForAnimal(sigla)

    fun getNascimentosForMatriz(sigla: String): Flow<List<Nascimento>> = dao.getNascimentosForMatriz(sigla)

    fun getReproducoesForMatriz(sigla: String): Flow<List<ReproducaoAcasalamento>> = dao.getReproducoesForMatriz(sigla)

    fun getSanidadesForAnimal(sigla: String): Flow<List<SanidadeMedicamento>> = dao.getSanidadesForAnimal(sigla)

    // Write operations
    suspend fun insertFazenda(fazenda: Fazenda) = dao.insertFazenda(fazenda)
    suspend fun updateFazenda(fazenda: Fazenda) = dao.updateFazenda(fazenda)
    suspend fun deleteFazenda(fazenda: Fazenda) = dao.deleteFazenda(fazenda)

    suspend fun insertPasto(pasto: Pasto) = dao.insertPasto(pasto)
    suspend fun updatePasto(pasto: Pasto) = dao.updatePasto(pasto)
    suspend fun deletePasto(pasto: Pasto) = dao.deletePasto(pasto)

    suspend fun insertAnimal(animal: Animal) = dao.insertAnimal(animal)
    suspend fun insertOrUpdateAnimal(animal: Animal) = dao.insertOrUpdateAnimal(animal)
    suspend fun updateAnimal(animal: Animal) = dao.updateAnimal(animal)
    suspend fun deleteAnimal(animal: Animal) = dao.deleteAnimal(animal)

    suspend fun insertCategoria(categoria: Categoria) = dao.insertCategoria(categoria)
    suspend fun updateCategoria(categoria: Categoria) = dao.updateCategoria(categoria)
    suspend fun deleteCategoria(categoria: Categoria) = dao.deleteCategoria(categoria)

    suspend fun insertPesagem(pesagem: PesagemAnimal) = dao.insertPesagem(pesagem)
    suspend fun deletePesagem(pesagem: PesagemAnimal) = dao.deletePesagem(pesagem)

    suspend fun insertMovimentacao(movimentacao: MovimentacaoAnimal) = dao.insertMovimentacao(movimentacao)
    suspend fun deleteMovimentacao(movimentacao: MovimentacaoAnimal) = dao.deleteMovimentacao(movimentacao)

    suspend fun insertNascimento(nascimento: Nascimento) = dao.insertNascimento(nascimento)
    suspend fun deleteNascimento(nascimento: Nascimento) = dao.deleteNascimento(nascimento)

    suspend fun insertReproducao(reproducao: ReproducaoAcasalamento) = dao.insertReproducao(reproducao)
    suspend fun deleteReproducao(reproducao: ReproducaoAcasalamento) = dao.deleteReproducao(reproducao)

    suspend fun insertSanidade(sanidade: SanidadeMedicamento) = dao.insertSanidade(sanidade)
    suspend fun deleteSanidade(sanidade: SanidadeMedicamento) = dao.deleteSanidade(sanidade)

    suspend fun insertProtocoloIATF(protocolo: ProtocoloIATF) = dao.insertProtocoloIATF(protocolo)
    suspend fun updateProtocoloIATF(protocolo: ProtocoloIATF) = dao.updateProtocoloIATF(protocolo)
    suspend fun deleteProtocoloIATF(protocolo: ProtocoloIATF) = dao.deleteProtocoloIATF(protocolo)
}
