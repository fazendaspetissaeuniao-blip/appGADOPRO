package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "fazendas")
data class Fazenda(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nome: String,
    val codigo: String,
    val localizacao: String = "",
    val proprietario: String = "",
    val produtorRural: String = "",
    val clienteVinculado: String = "",
    val observacoes: String = ""
) : Serializable

@Entity(tableName = "pastos")
data class Pasto(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nome: String,
    val fazendaId: Int,
    val capacidadeEstimada: Int = 0,
    val categoriaPredominante: String = "",
    val situacao: String = "Ativo", // e.g. Ativo, Em descanso, Degradado
    val observacoes: String = ""
) : Serializable

@Entity(tableName = "animais")
data class Animal(
    @PrimaryKey val siglaUsual: String, // Unique primary identifier
    val sisbov: String = "",
    val chipEletronico: String = "",
    val sequencia: String = "",
    val nomeCompleto: String = "",
    val fazendaId: Int = 0,
    val codigoFazenda: String = "",
    val pastoId: Int = 0,
    val codigoPasto: String = "",
    val sexo: String = "M", // M or F
    val raca: String = "Nelore",
    val pelagem: String = "Branca",
    val aptidao: String = "Corte",
    val categoria: String = "Bezerro",
    val finalidade: String = "",
    val faseProdutiva: String = "Cria", // Cria, Recria, Engorda
    val dataNascimento: Long = System.currentTimeMillis(),
    val idadeMeses: Int = 0,
    val dataDesmama: Long? = null,
    val ultimaLocalizacao: String = "",
    val situacaoAnimal: String = "Ativo", // Ativo, Vendido, Morto, Descarte
    val situacaoNoPasto: String = "",
    val ultimoPeso: Double = 0.0,
    val dataUltimaPesagem: Long? = null,
    val finalidadePesagem: String = "",
    val vendedorOrigem: String = "",
    val proprietario: String = "",
    val responsavel: String = "",
    val observacoes: String = ""
) : Serializable

@Entity(tableName = "categorias")
data class Categoria(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nome: String
) : Serializable

@Entity(tableName = "pesagens")
data class PesagemAnimal(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val animalSiglaUsual: String,
    val dataPesagem: Long = System.currentTimeMillis(),
    val peso: Double,
    val fazendaId: Int = 0,
    val pastoId: Int = 0,
    val finalidadePesagem: String = "",
    val grupoMedicao: String = "",
    val atributosMedicao: String = "",
    val responsavel: String = "",
    val observacoes: String = ""
) : Serializable

@Entity(tableName = "movimentacoes")
data class MovimentacaoAnimal(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val animalSiglaUsual: String,
    val dataMovimentacao: Long = System.currentTimeMillis(),
    val fazendaOrigemId: Int = 0,
    val pastoOrigemId: Int = 0,
    val fazendaDestinoId: Int = 0,
    val pastoDestinoId: Int = 0,
    val responsavel: String = "",
    val motivo: String = "",
    val observacoes: String = ""
) : Serializable

@Entity(tableName = "nascimentos")
data class Nascimento(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val bezerroSiglaUsual: String,
    val maeSiglaUsual: String = "",
    val paiSiglaUsual: String = "",
    val dataNascimento: Long = System.currentTimeMillis(),
    val sexo: String = "M",
    val pesoAoNascer: Double = 0.0,
    val fazendaId: Int = 0,
    val pastoId: Int = 0,
    val situacaoNascimento: String = "Normal",
    val observacoes: String = ""
) : Serializable

@Entity(tableName = "reproducao")
data class ReproducaoAcasalamento(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val matrizSiglaUsual: String,
    val touroUtilizado: String = "",
    val semenUtilizado: String = "",
    val tipoCobertura: String = "Inseminação", // Inseminação, Monta Natural, IATF
    val dataCobertura: Long = System.currentTimeMillis(),
    val estacaoMonta: String = "",
    val diagnosticoPrenhez: String = "Pendente", // Pendente, Prenha, Vazia
    val dataDiagnostico: Long? = null,
    val previsãoParto: Long? = null,
    val resultado: String = "",
    val observacoes: String = ""
) : Serializable

@Entity(tableName = "sanidade")
data class SanidadeMedicamento(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val animalSiglaUsual: String,
    val nomeMedicamento: String,
    val produtoConsumo: String = "",
    val dose: Double = 0.0,
    val unidade: String = "ml", // ml, g, dose, etc.
    val protocolo: String = "",
    val dataAplicacao: Long = System.currentTimeMillis(),
    val responsavel: String = "",
    val observacoes: String = ""
) : Serializable

@Entity(tableName = "iatf_protocolos")
data class ProtocoloIATF(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nomeProtocolo: String,
    val diasProtocolo: Int = 10,
    val medicamentosUtilizados: String = "",
    val produtosConsumo: String = "",
    val animaisParticipantes: String = "", // Comma-separated list of siglaUsual
    val dataInicio: Long = System.currentTimeMillis(),
    val dataExecucao: Long = System.currentTimeMillis(),
    val responsavel: String = "",
    val resultado: String = "",
    val observacoes: String = ""
) : Serializable
