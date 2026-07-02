package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface GadoProDao {

    // --- Fazenda ---
    @Query("SELECT * FROM fazendas ORDER BY nome ASC")
    fun getFazendas(): Flow<List<Fazenda>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFazenda(fazenda: Fazenda): Long

    @Update
    suspend fun updateFazenda(fazenda: Fazenda)

    @Delete
    suspend fun deleteFazenda(fazenda: Fazenda)


    // --- Pasto ---
    @Query("SELECT * FROM pastos ORDER BY nome ASC")
    fun getPastos(): Flow<List<Pasto>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPasto(pasto: Pasto): Long

    @Update
    suspend fun updatePasto(pasto: Pasto)

    @Delete
    suspend fun deletePasto(pasto: Pasto)


    // --- Animal ---
    @Query("SELECT * FROM animais ORDER BY siglaUsual ASC")
    fun getAnimais(): Flow<List<Animal>>

    @Query("SELECT * FROM animais WHERE siglaUsual = :siglaUsual LIMIT 1")
    fun getAnimalBySigla(siglaUsual: String): Flow<Animal?>

    @Query("SELECT * FROM animais WHERE siglaUsual = :siglaUsual LIMIT 1")
    suspend fun getAnimalBySiglaSync(siglaUsual: String): Animal?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAnimal(animal: Animal)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateAnimal(animal: Animal)

    @Update
    suspend fun updateAnimal(animal: Animal)

    @Delete
    suspend fun deleteAnimal(animal: Animal)


    // --- Categoria ---
    @Query("SELECT * FROM categorias ORDER BY nome ASC")
    fun getCategorias(): Flow<List<Categoria>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategoria(categoria: Categoria): Long

    @Update
    suspend fun updateCategoria(categoria: Categoria)

    @Delete
    suspend fun deleteCategoria(categoria: Categoria)


    // --- PesagemAnimal ---
    @Query("SELECT * FROM pesagens ORDER BY dataPesagem DESC")
    fun getPesagens(): Flow<List<PesagemAnimal>>

    @Query("SELECT * FROM pesagens WHERE animalSiglaUsual = :sigla ORDER BY dataPesagem DESC")
    fun getPesagensForAnimal(sigla: String): Flow<List<PesagemAnimal>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPesagem(pesagem: PesagemAnimal): Long

    @Delete
    suspend fun deletePesagem(pesagem: PesagemAnimal)


    // --- MovimentacaoAnimal ---
    @Query("SELECT * FROM movimentacoes ORDER BY dataMovimentacao DESC")
    fun getMovimentacoes(): Flow<List<MovimentacaoAnimal>>

    @Query("SELECT * FROM movimentacoes WHERE animalSiglaUsual = :sigla ORDER BY dataMovimentacao DESC")
    fun getMovimentacoesForAnimal(sigla: String): Flow<List<MovimentacaoAnimal>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMovimentacao(movimentacao: MovimentacaoAnimal): Long

    @Delete
    suspend fun deleteMovimentacao(movimentacao: MovimentacaoAnimal)


    // --- Nascimento ---
    @Query("SELECT * FROM nascimentos ORDER BY dataNascimento DESC")
    fun getNascimentos(): Flow<List<Nascimento>>

    @Query("SELECT * FROM nascimentos WHERE maeSiglaUsual = :maeSigla ORDER BY dataNascimento DESC")
    fun getNascimentosForMatriz(maeSigla: String): Flow<List<Nascimento>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNascimento(nascimento: Nascimento): Long

    @Delete
    suspend fun deleteNascimento(nascimento: Nascimento)


    // --- ReproducaoAcasalamento ---
    @Query("SELECT * FROM reproducao ORDER BY dataCobertura DESC")
    fun getReproducoes(): Flow<List<ReproducaoAcasalamento>>

    @Query("SELECT * FROM reproducao WHERE matrizSiglaUsual = :matrizSigla ORDER BY dataCobertura DESC")
    fun getReproducoesForMatriz(matrizSigla: String): Flow<List<ReproducaoAcasalamento>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReproducao(reproducao: ReproducaoAcasalamento): Long

    @Delete
    suspend fun deleteReproducao(reproducao: ReproducaoAcasalamento)


    // --- SanidadeMedicamento ---
    @Query("SELECT * FROM sanidade ORDER BY dataAplicacao DESC")
    fun getSanidades(): Flow<List<SanidadeMedicamento>>

    @Query("SELECT * FROM sanidade WHERE animalSiglaUsual = :sigla ORDER BY dataAplicacao DESC")
    fun getSanidadesForAnimal(sigla: String): Flow<List<SanidadeMedicamento>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSanidade(sanidade: SanidadeMedicamento): Long

    @Delete
    suspend fun deleteSanidade(sanidade: SanidadeMedicamento)


    // --- ProtocoloIATF ---
    @Query("SELECT * FROM iatf_protocolos ORDER BY dataInicio DESC")
    fun getProtocolosIATF(): Flow<List<ProtocoloIATF>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProtocoloIATF(protocolo: ProtocoloIATF): Long

    @Update
    suspend fun updateProtocoloIATF(protocolo: ProtocoloIATF)

    @Delete
    suspend fun deleteProtocoloIATF(protocolo: ProtocoloIATF)
}
