package com.example.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class GadoProViewModel(private val repository: GadoProRepository) : ViewModel() {

    // --- UI State for Navigation ---
    private val _currentScreen = MutableStateFlow(GadoProScreen.DASHBOARD)
    val currentScreen: StateFlow<GadoProScreen> = _currentScreen.asStateFlow()

    fun navigateTo(screen: GadoProScreen) {
        _currentScreen.value = screen
    }

    // --- Selected Animal for Detail View ---
    private val _selectedAnimalSigla = MutableStateFlow<String?>(null)
    val selectedAnimalSigla: StateFlow<String?> = _selectedAnimalSigla.asStateFlow()

    fun selectAnimal(sigla: String?) {
        _selectedAnimalSigla.value = sigla
    }

    // --- Flow States from DB ---
    val fazendas = repository.fazendas.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val pastos = repository.pastos.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val animais = repository.animais.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val categorias = repository.categorias.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val pesagens = repository.pesagens.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val movimentacoes = repository.movimentacoes.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val nascimentos = repository.nascimentos.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val reproducoes = repository.reproducoes.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val sanidades = repository.sanidades.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val iatfs = repository.iatfs.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    // --- Alerts and Feedback ---
    private val _alertMessage = MutableStateFlow<String?>(null)
    val alertMessage: StateFlow<String?> = _alertMessage.asStateFlow()

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage.asStateFlow()

    fun clearAlert() { _alertMessage.value = null }
    fun clearSuccess() { _successMessage.value = null }

    // --- Search & Filter States ---
    val searchQuery = MutableStateFlow("")
    val filterFazendaId = MutableStateFlow<Int?>(null)
    val filterPastoId = MutableStateFlow<Int?>(null)
    val filterFaseProdutiva = MutableStateFlow<String?>(null)
    val filterCategoria = MutableStateFlow<String?>(null)
    val filterSexo = MutableStateFlow<String?>(null)
    val filterRaca = MutableStateFlow<String?>(null)

    // --- Dynamic Details Flows for Selected Animal ---
    val selectedAnimalDetail: StateFlow<Animal?> = _selectedAnimalSigla
        .flatMapLatest { sigla ->
            if (sigla != null) repository.getAnimalBySigla(sigla) else flowOf(null)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val selectedAnimalPesagens: Flow<List<PesagemAnimal>> = _selectedAnimalSigla
        .flatMapLatest { sigla ->
            if (sigla != null) repository.getPesagensForAnimal(sigla) else flowOf(emptyList())
        }

    val selectedAnimalMovimentacoes: Flow<List<MovimentacaoAnimal>> = _selectedAnimalSigla
        .flatMapLatest { sigla ->
            if (sigla != null) repository.getMovimentacoesForAnimal(sigla) else flowOf(emptyList())
        }

    val selectedAnimalReproducoes: Flow<List<ReproducaoAcasalamento>> = _selectedAnimalSigla
        .flatMapLatest { sigla ->
            if (sigla != null) repository.getReproducoesForMatriz(sigla) else flowOf(emptyList())
        }

    val selectedAnimalSanidades: Flow<List<SanidadeMedicamento>> = _selectedAnimalSigla
        .flatMapLatest { sigla ->
            if (sigla != null) repository.getSanidadesForAnimal(sigla) else flowOf(emptyList())
        }

    val selectedAnimalNascimentos: Flow<List<Nascimento>> = _selectedAnimalSigla
        .flatMapLatest { sigla ->
            if (sigla != null) repository.getNascimentosForMatriz(sigla) else flowOf(emptyList())
        }

    init {
        // Pre-populate DB if completely empty
        viewModelScope.launch {
            repository.fazendas.first().let { currentFazendas ->
                if (currentFazendas.isEmpty()) {
                    prepopulateData()
                }
            }
        }
    }

    private suspend fun prepopulateData() {
        // 1. Categories
        val defaultCategories = listOf(
            "Bezerro", "Bezerra", "Garrote", "Novilha", 
            "Boi magro", "Boi gordo", "Vaca", "Matriz", 
            "Touro", "Reprodutor", "Descarte"
        )
        for (cat in defaultCategories) {
            repository.insertCategoria(Categoria(nome = cat))
        }

        // 2. Fazendas
        val petissaId = repository.insertFazenda(
            Fazenda(
                nome = "Fazenda Petissa",
                codigo = "FP01",
                localizacao = "Rondonópolis - MT",
                proprietario = "Silvio Santos",
                produtorRural = "João Gado",
                clienteVinculado = "Frigoleste",
                observacoes = "Propriedade focada em cria e engorda."
            )
        ).toInt()

        val uniaoId = repository.insertFazenda(
            Fazenda(
                nome = "Fazenda União",
                codigo = "FU02",
                localizacao = "Ji-Paraná - RO",
                proprietario = "Antônio Fagundes",
                produtorRural = "Carlos Pecuária",
                clienteVinculado = "JBS",
                observacoes = "Propriedade excelente para recria."
            )
        ).toInt()

        // 3. Pastos
        val pastoBaixadaId = repository.insertPasto(
            Pasto(
                nome = "Pasto da Baixada",
                fazendaId = petissaId,
                capacidadeEstimada = 150,
                categoriaPredominante = "Matriz",
                situacao = "Ativo",
                observacoes = "Braquiária alta, excelente nutrição."
            )
        ).toInt()

        val pastoMorroId = repository.insertPasto(
            Pasto(
                nome = "Pasto do Morro",
                fazendaId = petissaId,
                capacidadeEstimada = 100,
                categoriaPredominante = "Boi gordo",
                situacao = "Ativo",
                observacoes = "Requer manutenção de cercas."
            )
        ).toInt()

        val pastoCorredorId = repository.insertPasto(
            Pasto(
                nome = "Pasto Corredor",
                fazendaId = uniaoId,
                capacidadeEstimada = 200,
                categoriaPredominante = "Garrote",
                situacao = "Ativo",
                observacoes = "Pasto rotacionado recente."
            )
        ).toInt()

        // 4. Animais
        val a1 = Animal(
            siglaUsual = "PET-001",
            sisbov = "31245678121",
            chipEletronico = "982000123456781",
            sequencia = "001",
            nomeCompleto = "Mimosa Nelore FP",
            fazendaId = petissaId,
            codigoFazenda = "FP01",
            pastoId = pastoBaixadaId,
            codigoPasto = "PB01",
            sexo = "F",
            raca = "Nelore",
            pelagem = "Branca",
            aptidao = "Cria",
            categoria = "Matriz",
            faseProdutiva = "Cria",
            dataNascimento = System.currentTimeMillis() - 36 * 30 * 24 * 3600 * 1000L, // 3 years old
            idadeMeses = 36,
            ultimoPeso = 420.0,
            dataUltimaPesagem = System.currentTimeMillis() - 5 * 24 * 3600 * 1000L,
            proprietario = "Silvio Santos",
            responsavel = "João Gado"
        )

        val a2 = Animal(
            siglaUsual = "PET-002",
            sisbov = "31245678122",
            chipEletronico = "982000123456782",
            sequencia = "002",
            nomeCompleto = "Touro Brutus",
            fazendaId = petissaId,
            codigoFazenda = "FP01",
            pastoId = pastoMorroId,
            codigoPasto = "PM02",
            sexo = "M",
            raca = "Nelore",
            pelagem = "Cinza",
            aptidao = "Reprodução",
            categoria = "Reprodutor",
            faseProdutiva = "Engorda",
            dataNascimento = System.currentTimeMillis() - 48 * 30 * 24 * 3600 * 1000L,
            idadeMeses = 48,
            ultimoPeso = 850.0,
            dataUltimaPesagem = System.currentTimeMillis() - 12 * 24 * 3600 * 1000L,
            proprietario = "Silvio Santos",
            responsavel = "João Gado"
        )

        val a3 = Animal(
            siglaUsual = "UNI-101",
            sisbov = "31245678123",
            chipEletronico = "982000123456783",
            sequencia = "101",
            nomeCompleto = "Bezerra Esperança",
            fazendaId = uniaoId,
            codigoFazenda = "FU02",
            pastoId = pastoCorredorId,
            codigoPasto = "PC03",
            sexo = "F",
            raca = "Nelore",
            pelagem = "Branca",
            aptidao = "Corte",
            categoria = "Bezerra",
            faseProdutiva = "Recria",
            dataNascimento = System.currentTimeMillis() - 12 * 30 * 24 * 3600 * 1000L,
            idadeMeses = 12,
            ultimoPeso = 210.0,
            dataUltimaPesagem = System.currentTimeMillis() - 2 * 24 * 3600 * 1000L,
            proprietario = "Antônio Fagundes",
            responsavel = "Carlos Pecuária"
        )

        repository.insertAnimal(a1)
        repository.insertAnimal(a2)
        repository.insertAnimal(a3)

        // 6. Pesagens
        repository.insertPesagem(PesagemAnimal(animalSiglaUsual = "PET-001", peso = 405.0, dataPesagem = System.currentTimeMillis() - 30 * 24 * 3600 * 1000L, fazendaId = petissaId, pastoId = pastoBaixadaId, finalidadePesagem = "Rotina"))
        repository.insertPesagem(PesagemAnimal(animalSiglaUsual = "PET-001", peso = 420.0, dataPesagem = System.currentTimeMillis() - 5 * 24 * 3600 * 1000L, fazendaId = petissaId, pastoId = pastoBaixadaId, finalidadePesagem = "Controle Mensal"))
        repository.insertPesagem(PesagemAnimal(animalSiglaUsual = "PET-002", peso = 830.0, dataPesagem = System.currentTimeMillis() - 40 * 24 * 3600 * 1000L, fazendaId = petissaId, pastoId = pastoMorroId, finalidadePesagem = "Entrada"))
        repository.insertPesagem(PesagemAnimal(animalSiglaUsual = "PET-002", peso = 850.0, dataPesagem = System.currentTimeMillis() - 12 * 24 * 3600 * 1000L, fazendaId = petissaId, pastoId = pastoMorroId, finalidadePesagem = "Controle Mensal"))
        repository.insertPesagem(PesagemAnimal(animalSiglaUsual = "UNI-101", peso = 210.0, dataPesagem = System.currentTimeMillis() - 2 * 24 * 3600 * 1000L, fazendaId = uniaoId, pastoId = pastoCorredorId, finalidadePesagem = "Desmama"))

        // 7. Sanidade / Medicamentos
        repository.insertSanidade(SanidadeMedicamento(animalSiglaUsual = "PET-001", nomeMedicamento = "Aftosa Tri-Anual", dose = 2.0, unidade = "ml", protocolo = "Campanha Nacional", dataAplicacao = System.currentTimeMillis() - 15 * 24 * 3600 * 1000L, responsavel = "João Gado"))
        repository.insertSanidade(SanidadeMedicamento(animalSiglaUsual = "UNI-101", nomeMedicamento = "Vermífugo Potente", dose = 5.0, unidade = "ml", protocolo = "Desmama", dataAplicacao = System.currentTimeMillis() - 2 * 24 * 3600 * 1000L, responsavel = "Carlos Pecuária"))

        // 8. Reprodução
        repository.insertReproducao(ReproducaoAcasalamento(matrizSiglaUsual = "PET-001", touroUtilizado = "PET-002", semenUtilizado = "Genética Brutus", tipoCobertura = "Inseminação", dataCobertura = System.currentTimeMillis() - 90 * 24 * 3600 * 1000L, diagnosticoPrenhez = "Prenha", dataDiagnostico = System.currentTimeMillis() - 30 * 24 * 3600 * 1000L, previsãoParto = System.currentTimeMillis() + 190 * 24 * 3600 * 1000L))
    }

    // --- Core Operations with Validation ---

    // 1. Register Animal (Checks for uniqueness of siglaUsual)
    fun addAnimal(animal: Animal, onResult: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            val exists = repository.getAnimalBySiglaSync(animal.siglaUsual)
            if (exists != null) {
                _alertMessage.value = "Bloqueado: A sigla usual '${animal.siglaUsual}' já existe no sistema! Escolha um identificador único."
                onResult(false)
            } else {
                repository.insertAnimal(animal)
                _successMessage.value = "Animal '${animal.siglaUsual}' cadastrado com sucesso!"
                onResult(true)
            }
        }
    }

    fun editAnimal(animal: Animal) {
        viewModelScope.launch {
            repository.updateAnimal(animal)
            _successMessage.value = "Animal '${animal.siglaUsual}' atualizado com sucesso!"
        }
    }

    fun deleteAnimal(animal: Animal) {
        viewModelScope.launch {
            repository.deleteAnimal(animal)
            _successMessage.value = "Animal '${animal.siglaUsual}' excluído do sistema."
            if (_selectedAnimalSigla.value == animal.siglaUsual) {
                _selectedAnimalSigla.value = null
            }
        }
    }

    // 2. Register Weighing (Updates Animal record automatically)
    fun addPesagem(pesagem: PesagemAnimal) {
        viewModelScope.launch {
            repository.insertPesagem(pesagem)
            // Fetch animal and update
            val animal = repository.getAnimalBySiglaSync(pesagem.animalSiglaUsual)
            if (animal != null) {
                val updatedAnimal = animal.copy(
                    ultimoPeso = pesagem.peso,
                    dataUltimaPesagem = pesagem.dataPesagem,
                    finalidadePesagem = pesagem.finalidadePesagem
                )
                repository.updateAnimal(updatedAnimal)
            }
            _successMessage.value = "Pesagem de ${pesagem.peso}kg registrada para '${pesagem.animalSiglaUsual}'!"
        }
    }

    fun deletePesagem(pesagem: PesagemAnimal) {
        viewModelScope.launch {
            repository.deletePesagem(pesagem)
            _successMessage.value = "Registro de pesagem excluído."
        }
    }

    // 3. Register Movement (Updates Animal's farm/pasture automatically)
    fun addMovimentacao(mov: MovimentacaoAnimal) {
        viewModelScope.launch {
            repository.insertMovimentacao(mov)
            val animal = repository.getAnimalBySiglaSync(mov.animalSiglaUsual)
            if (animal != null) {
                val updatedAnimal = animal.copy(
                    fazendaId = mov.fazendaDestinoId,
                    pastoId = mov.pastoDestinoId,
                    ultimaLocalizacao = "Pasto ID ${mov.pastoDestinoId}"
                )
                repository.updateAnimal(updatedAnimal)
            }
            _successMessage.value = "Animal '${mov.animalSiglaUsual}' transferido com sucesso!"
        }
    }

    fun deleteMovimentacao(mov: MovimentacaoAnimal) {
        viewModelScope.launch {
            repository.deleteMovimentacao(mov)
            _successMessage.value = "Registro de movimentação excluído."
        }
    }

    // 4. Register Birth (Creates Birth record and auto-inserts the calf as a new Animal in the system)
    fun addNascimento(nasc: Nascimento) {
        viewModelScope.launch {
            // First check if calf sigla is unique
            val exists = repository.getAnimalBySiglaSync(nasc.bezerroSiglaUsual)
            if (exists != null) {
                _alertMessage.value = "Falha no Nascimento: A sigla usual '${nasc.bezerroSiglaUsual}' do bezerro já existe!"
                return@launch
            }
            // Insert birth
            repository.insertNascimento(nasc)
            // Create corresponding newborn animal in the system
            val calf = Animal(
                siglaUsual = nasc.bezerroSiglaUsual,
                nomeCompleto = "Bezerro filho de ${nasc.maeSiglaUsual}",
                fazendaId = nasc.fazendaId,
                pastoId = nasc.pastoId,
                sexo = nasc.sexo,
                raca = "Nelore",
                categoria = if (nasc.sexo == "F") "Bezerra" else "Bezerro",
                faseProdutiva = "Cria",
                dataNascimento = nasc.dataNascimento,
                ultimoPeso = nasc.pesoAoNascer,
                dataUltimaPesagem = nasc.dataNascimento,
                finalidadePesagem = "Nascimento",
                observacoes = "Nascimento registrado. Mãe: ${nasc.maeSiglaUsual}. Pai: ${nasc.paiSiglaUsual}."
            )
            repository.insertAnimal(calf)
            _successMessage.value = "Nascimento registrado! Bezerro '${nasc.bezerroSiglaUsual}' foi adicionado automaticamente ao rebanho na fase de Cria."
        }
    }

    fun deleteNascimento(nasc: Nascimento) {
        viewModelScope.launch {
            repository.deleteNascimento(nasc)
            _successMessage.value = "Registro de nascimento removido."
        }
    }

    // --- Fazenda, Pasto, Categoria, Reproducao, Sanidade, IATF CRUD ---
    fun addFazenda(f: Fazenda) { viewModelScope.launch { repository.insertFazenda(f); _successMessage.value = "Fazenda '${f.nome}' cadastrada!" } }
    fun editFazenda(f: Fazenda) { viewModelScope.launch { repository.updateFazenda(f); _successMessage.value = "Fazenda '${f.nome}' atualizada!" } }
    fun deleteFazenda(f: Fazenda) { viewModelScope.launch { repository.deleteFazenda(f); _successMessage.value = "Fazenda excluída!" } }

    fun addPasto(p: Pasto) { viewModelScope.launch { repository.insertPasto(p); _successMessage.value = "Pasto '${p.nome}' cadastrado!" } }
    fun editPasto(p: Pasto) { viewModelScope.launch { repository.updatePasto(p); _successMessage.value = "Pasto '${p.nome}' atualizado!" } }
    fun deletePasto(p: Pasto) { viewModelScope.launch { repository.deletePasto(p); _successMessage.value = "Pasto excluído!" } }

    fun addCategoria(c: Categoria) { viewModelScope.launch { repository.insertCategoria(c); _successMessage.value = "Categoria '${c.nome}' cadastrada!" } }
    fun editCategoria(c: Categoria) { viewModelScope.launch { repository.updateCategoria(c); _successMessage.value = "Categoria '${c.nome}' atualizada!" } }
    fun deleteCategoria(c: Categoria) { viewModelScope.launch { repository.deleteCategoria(c); _successMessage.value = "Categoria excluída!" } }

    fun addReproducao(r: ReproducaoAcasalamento) { viewModelScope.launch { repository.insertReproducao(r); _successMessage.value = "Registro reprodutivo salvo!" } }
    fun deleteReproducao(r: ReproducaoAcasalamento) { viewModelScope.launch { repository.deleteReproducao(r); _successMessage.value = "Registro reprodutivo removido." } }

    fun addSanidade(s: SanidadeMedicamento) { viewModelScope.launch { repository.insertSanidade(s); _successMessage.value = "Medicamento aplicado com sucesso!" } }
    fun deleteSanidade(s: SanidadeMedicamento) { viewModelScope.launch { repository.deleteSanidade(s); _successMessage.value = "Registro de sanidade removido." } }

    fun addProtocoloIATF(p: ProtocoloIATF) { viewModelScope.launch { repository.insertProtocoloIATF(p); _successMessage.value = "Protocolo IATF '${p.nomeProtocolo}' criado!" } }
    fun editProtocoloIATF(p: ProtocoloIATF) { viewModelScope.launch { repository.updateProtocoloIATF(p); _successMessage.value = "Protocolo IATF '${p.nomeProtocolo}' atualizado!" } }
    fun deleteProtocoloIATF(p: ProtocoloIATF) { viewModelScope.launch { repository.deleteProtocoloIATF(p); _successMessage.value = "Protocolo IATF excluído." } }


    // --- SPREADSHEET DATALIST IMPORT SYSTEM ---
    fun importSpreadsheetData(
        type: String, // "fazendas", "pastos", "animais", "categorias", "pesagens", "nascimentos"
        rawText: String,
        onComplete: (successCount: Int, errorList: List<String>) -> Unit
    ) {
        viewModelScope.launch {
            val lines = rawText.split("\n").map { it.trim() }.filter { it.isNotEmpty() }
            if (lines.isEmpty()) {
                onComplete(0, listOf("Nenhum dado encontrado para importar."))
                return@launch
            }

            var successCount = 0
            val errors = mutableListOf<String>()

            // Header evaluation or direct parse (comma/semicolon/tab delimited)
            lines.forEachIndexed { index, line ->
                // Skip optional header line if it contains known text
                if (index == 0 && (line.lowercase().contains("nome") || line.lowercase().contains("sigla") || line.lowercase().contains("usual") || line.lowercase().contains("peso"))) {
                    // It's a header line, skip it
                    return@forEachIndexed
                }

                val tokens = line.split(Regex("[,;\t]")).map { it.trim() }
                
                try {
                    when (type.lowercase()) {
                        "fazendas" -> {
                            if (tokens.size < 2) {
                                errors.add("Linha ${index + 1}: Requer pelo menos 'Nome' e 'Código'.")
                                return@forEachIndexed
                            }
                            val fazenda = Fazenda(
                                nome = tokens[0],
                                codigo = tokens[1],
                                localizacao = tokens.getOrNull(2) ?: "",
                                proprietario = tokens.getOrNull(3) ?: "",
                                produtorRural = tokens.getOrNull(4) ?: "",
                                clienteVinculado = tokens.getOrNull(5) ?: ""
                            )
                            repository.insertFazenda(fazenda)
                            successCount++
                        }
                        "pastos" -> {
                            if (tokens.size < 3) {
                                errors.add("Linha ${index + 1}: Requer 'Nome', 'Fazenda ID' e 'Capacidade'.")
                                return@forEachIndexed
                            }
                            val pasto = Pasto(
                                nome = tokens[0],
                                fazendaId = tokens[1].toIntOrNull() ?: 0,
                                capacidadeEstimada = tokens[2].toIntOrNull() ?: 50,
                                categoriaPredominante = tokens.getOrNull(3) ?: "",
                                situacao = tokens.getOrNull(4) ?: "Ativo"
                            )
                            repository.insertPasto(pasto)
                            successCount++
                        }
                        "categorias" -> {
                            if (tokens.isEmpty()) {
                                errors.add("Linha ${index + 1}: Nome da categoria vazio.")
                                return@forEachIndexed
                            }
                            repository.insertCategoria(Categoria(nome = tokens[0]))
                            successCount++
                        }
                        "animais" -> {
                            if (tokens.size < 5) {
                                errors.add("Linha ${index + 1}: Dados insuficientes. Necessário: 'Sigla Usual', 'Nome', 'Sexo', 'Raça', 'Fase Produtiva'")
                                return@forEachIndexed
                            }
                            val sigla = tokens[0]
                            val nome = tokens[1]
                            val sexo = tokens[2].uppercase()
                            val raca = tokens[3]
                            val fase = tokens[4] // Cria, Recria, Engorda

                            // CRITICAL DUPLICATE VALIDATION RULE:
                            val existing = repository.getAnimalBySiglaSync(sigla)
                            if (existing != null) {
                                errors.add("Linha ${index + 1}: Bloqueado! A sigla usual '$sigla' já está cadastrada no sistema.")
                                return@forEachIndexed
                            }

                            val animal = Animal(
                                siglaUsual = sigla,
                                nomeCompleto = nome,
                                sexo = if (sexo.startsWith("F")) "F" else "M",
                                raca = raca,
                                faseProdutiva = if (fase.lowercase().contains("recria")) "Recria" else if (fase.lowercase().contains("engorda")) "Engorda" else "Cria",
                                categoria = tokens.getOrNull(5) ?: "Bezerro",
                                sisbov = tokens.getOrNull(6) ?: "",
                                chipEletronico = tokens.getOrNull(7) ?: "",
                                ultimoPeso = tokens.getOrNull(8)?.toDoubleOrNull() ?: 0.0,
                                dataUltimaPesagem = if (tokens.getOrNull(8)?.toDoubleOrNull() != null) System.currentTimeMillis() else null,
                                proprietario = tokens.getOrNull(9) ?: "",
                                responsavel = tokens.getOrNull(10) ?: ""
                            )
                            repository.insertAnimal(animal)
                            successCount++
                        }
                        "pesagens" -> {
                            if (tokens.size < 2) {
                                errors.add("Linha ${index + 1}: Necessário 'Sigla Usual' e 'Peso'")
                                return@forEachIndexed
                            }
                            val sigla = tokens[0]
                            val pesoVal = tokens[1].toDoubleOrNull()
                            if (pesoVal == null) {
                                errors.add("Linha ${index + 1}: Peso inválido para '$sigla'")
                                return@forEachIndexed
                            }

                            val pesagem = PesagemAnimal(
                                animalSiglaUsual = sigla,
                                peso = pesoVal,
                                finalidadePesagem = tokens.getOrNull(2) ?: "Rotina",
                                responsavel = tokens.getOrNull(3) ?: "Importador"
                            )
                            // insert pesagem & update animal
                            repository.insertPesagem(pesagem)
                            val animal = repository.getAnimalBySiglaSync(sigla)
                            if (animal != null) {
                                repository.updateAnimal(
                                    animal.copy(
                                        ultimoPeso = pesoVal,
                                        dataUltimaPesagem = System.currentTimeMillis(),
                                        finalidadePesagem = pesagem.finalidadePesagem
                                    )
                                )
                            }
                            successCount++
                        }
                        "nascimentos" -> {
                            if (tokens.size < 3) {
                                errors.add("Linha ${index + 1}: Necessário 'Sigla Bezerro', 'Mãe/Matriz', 'Sexo'")
                                return@forEachIndexed
                            }
                            val calfSigla = tokens[0]
                            val maeSigla = tokens[1]
                            val sexo = if (tokens[2].uppercase().startsWith("F")) "F" else "M"

                            val exists = repository.getAnimalBySiglaSync(calfSigla)
                            if (exists != null) {
                                errors.add("Linha ${index + 1}: Bezerro '$calfSigla' já cadastrado!")
                                return@forEachIndexed
                            }

                            val birth = Nascimento(
                                bezerroSiglaUsual = calfSigla,
                                maeSiglaUsual = maeSigla,
                                paiSiglaUsual = tokens.getOrNull(3) ?: "",
                                sexo = sexo,
                                pesoAoNascer = tokens.getOrNull(4)?.toDoubleOrNull() ?: 30.0,
                                situacaoNascimento = tokens.getOrNull(5) ?: "Normal"
                            )
                            repository.insertNascimento(birth)

                            // Create newborn
                            val calf = Animal(
                                siglaUsual = calfSigla,
                                nomeCompleto = "Bezerro importado de $maeSigla",
                                sexo = sexo,
                                raca = "Nelore",
                                categoria = if (sexo == "F") "Bezerra" else "Bezerro",
                                faseProdutiva = "Cria",
                                dataNascimento = System.currentTimeMillis(),
                                ultimoPeso = birth.pesoAoNascer,
                                dataUltimaPesagem = System.currentTimeMillis(),
                                finalidadePesagem = "Nascimento",
                                observacoes = "Importado via planilha."
                            )
                            repository.insertAnimal(calf)
                            successCount++
                        }
                        else -> {
                            errors.add("Tipo de importação desconhecido: $type")
                        }
                    }
                } catch (e: Exception) {
                    errors.add("Linha ${index + 1}: Erro inesperado - ${e.localizedMessage}")
                }
            }

            if (errors.isNotEmpty()) {
                _alertMessage.value = "Importação concluída com alguns alertas/erros (ver relatório)."
            } else {
                _successMessage.value = "Sucesso! $successCount registros importados com sucesso."
            }
            onComplete(successCount, errors)
        }
    }
}

// Custom Screen Definition for GadoPro
enum class GadoProScreen(val title: String) {
    DASHBOARD("Dashboard Geral"),
    FAZENDAS("Controle de Fazendas"),
    PASTOS("Gestão de Pastos"),
    ANIMAIS("Cadastro de Animais"),
    CATEGORIAS("Categorias de Gado"),
    CRIA("Fase de Cria (Nascimento/Desmame)"),
    RECRIA("Fase de Recria (Crescimento)"),
    ENGORDA("Fase de Engorda (Terminação)"),
    PESAGENS("Histórico de Pesagens"),
    MOVIMENTACOES("Transferências de Pasto"),
    NASCIMENTOS("Controle de Nascimentos"),
    GENEALOGIA("Genealogia e Origem"),
    REPRODUCAO("Reprodução e Estação"),
    IATF("Protocolos IATF"),
    SISBOV("Cadastro SISBOV"),
    SANIDADE("Sanidade e Vacinas"),
    RELATORIOS("Painel de Relatórios"),
    IMPORTACAO("Importação de Dados"),
    CONFIGURACOES("Configurações do Sistema")
}

// ViewModel Factory
class GadoProViewModelFactory(private val repository: GadoProRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(GadoProViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return GadoProViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
