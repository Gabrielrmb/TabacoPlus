package com.example.tabacoplus

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color


data class RegistroTabaco(val classe: String, val peso: Double)

private const val PREFS_NAME = "tabacoplus_prefs"
private const val CHAVE_REGISTROS = "registros"
private const val CHAVE_PRECOS = "precos"

fun salvarRegistros(context: Context, registros: List<RegistroTabaco>) {
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    val texto = registros.joinToString("\n") { "${it.classe},${it.peso}" }
    prefs.edit().putString(CHAVE_REGISTROS, texto).apply()
}

fun carregarRegistros(context: Context): MutableList<RegistroTabaco> {
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    val texto = prefs.getString(CHAVE_REGISTROS, "") ?: ""
    if (texto.isBlank()) return mutableStateListOf()

    val lista = texto.split("\n").mapNotNull { linha ->
        val partes = linha.split(",")
        if (partes.size == 2) {
            val peso = partes[1].toDoubleOrNull()
            if (peso != null) RegistroTabaco(partes[0], peso) else null
        } else null
    }
    return lista.toMutableStateList()
}

fun salvarPrecos(context: Context, precos: Map<String, String>) {
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    val texto = precos.entries.joinToString("\n") { "${it.key},${it.value}" }
    prefs.edit().putString(CHAVE_PRECOS, texto).apply()
}

fun carregarPrecos(context: Context): MutableMap<String, String> {
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    val texto = prefs.getString(CHAVE_PRECOS, "") ?: ""
    val mapa = mutableStateMapOf<String, String>()
    if (texto.isNotBlank()) {
        texto.split("\n").forEach { linha ->
            val partes = linha.split(",")
            if (partes.size == 2) {
                mapa[partes[0]] = partes[1]
            }
        }
    }
    return mapa
}

private val CoresVerdes = lightColorScheme(
    primary = Color(0xFF2E7D32),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFA5D6A7),
    onPrimaryContainer = Color(0xFF1B5E20),
    secondary = Color(0xFF558B2F),
    surfaceVariant = Color(0xFFC8E6C9),
    onSurfaceVariant = Color(0xFF1B5E20)
)


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme (colorScheme = CoresVerdes){
                Surface(modifier = Modifier.fillMaxSize()) {
                    AppPrincipal()
                }
            }
        }
    }
}

@Composable
fun AppPrincipal() {
    val context = LocalContext.current


    val registros = remember { carregarRegistros(context) }
    val precosPorClasse = remember { carregarPrecos(context) }

    var telaAtual by remember { mutableStateOf("inicio") }

    when (telaAtual) {
        "inicio" -> TelaInicial(
            onCadastrarClick = { telaAtual = "cadastro" },
            onPesoTotalClick = { telaAtual = "total" },
            onSimularClick = { telaAtual = "simular" }
        )
        "cadastro" -> TelaCadastro(
            registros = registros,
            onVoltar = { telaAtual = "inicio" }
        )
        "total" -> TelaTotal(
            registros = registros,
            onVoltar = { telaAtual = "inicio" }
        )
        "simular" -> TelaSimular(
            registros = registros,
            precosPorClasse = precosPorClasse,
            onVoltar = { telaAtual = "inicio" }
        )
    }
}

@Composable
fun TelaInicial(
    onCadastrarClick: () -> Unit,
    onPesoTotalClick: () -> Unit,
    onSimularClick: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(androidx.compose.ui.graphics.Color(0xFF2E7D32))
                .padding(vertical = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "TABACOPLUS",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Button(
                onClick = onCadastrarClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text("Cadastrar", fontSize = 16.sp)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onPesoTotalClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text("Peso Total", fontSize = 16.sp)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onSimularClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text("Simular Valor", fontSize = 16.sp)
            }
        }
    }
}

@Composable
fun TelaCadastro(registros: MutableList<RegistroTabaco>, onVoltar: () -> Unit) {
    val context = LocalContext.current
    var classe by remember { mutableStateOf("") }
    var peso by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        TextButton(onClick = onVoltar) {
            Text("Voltar")
        }

        Text(
            text = "Cadastro de Fardos",
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = classe,
            onValueChange = { classe = it.uppercase() },
            label = { Text("Classe do Fardo") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = peso,
            onValueChange = { peso = it },
            label = { Text("Peso (kg)") },
            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                keyboardType = KeyboardType.Decimal
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                val pesoDouble = peso.replace(",", ".").toDoubleOrNull()
                if (classe.isNotBlank() && pesoDouble != null) {
                    registros.add(RegistroTabaco(classe, pesoDouble))
                    salvarRegistros(context, registros)
                    classe = ""
                    peso = ""
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Salvar")
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Registros Salvos:",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn {
            itemsIndexed(registros) { index, registro ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Fardo nº: ${index + 1}")
                            Text("Classe: ${registro.classe}")
                            Text("Peso: ${registro.peso} kg")
                        }

                        IconButton(onClick = {
                            registros.remove(registro)
                            salvarRegistros(context, registros)
                        }) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Excluir fardo"
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TelaTotal(registros: List<RegistroTabaco>, onVoltar: () -> Unit) {
    val pesoTotal = registros.sumOf { it.peso }
    val quantidadeFardos = registros.size

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        TextButton(onClick = onVoltar) {
            Text("Voltar")
        }

        Text(
            text = "Resumo Total",
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(24.dp))

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Total de fardos: $quantidadeFardos",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Peso total: $pesoTotal kg",
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Detalhamento por classe:",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(8.dp))

        val totalPorClasse = registros.groupBy { it.classe }
            .mapValues { entrada -> entrada.value.sumOf { it.peso } }

        LazyColumn {
            items(totalPorClasse.entries.toList()) { entrada ->
                Card(modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Classe: ${entrada.key}")
                        Text("${entrada.value} kg")
                    }
                }
            }
        }
    }
}

@Composable
fun TelaSimular(
    registros: List<RegistroTabaco>,
    precosPorClasse: MutableMap<String, String>,
    onVoltar: () -> Unit
) {
    val context = LocalContext.current

    val pesoPorClasse = registros.groupBy { it.classe }
        .mapValues { entrada -> entrada.value.sumOf { it.peso } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        TextButton(onClick = onVoltar) {
            Text("Voltar")
        }

        Text(
            text = "Simular Valor",
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(8.dp))

        if (pesoPorClasse.isEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))
            Text("Cadastre fardos primeiro para simular o valor.")
            return
        }

        Text(
            text = "Informe o preço por kg de cada classe:",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(modifier = Modifier.weight(1f)) {
            items(pesoPorClasse.entries.toList()) { entrada ->
                val classe = entrada.key
                val pesoClasse = entrada.value

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Classe: $classe  •  Peso: $pesoClasse kg")

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = precosPorClasse[classe] ?: "",
                            onValueChange = {
                                precosPorClasse[classe] = it
                                salvarPrecos(context, precosPorClasse)
                            },
                            label = { Text("Preço por kg (R$)") },
                            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                                keyboardType = KeyboardType.Decimal
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        val precoDouble = precosPorClasse[classe]?.replace(",", ".")?.toDoubleOrNull()
                        if (precoDouble != null) {
                            val valorClasse = pesoClasse * precoDouble
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Valor da classe: R$ %.2f".format(valorClasse),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        val valorTotal = pesoPorClasse.entries.sumOf { (classe, pesoClasse) ->
            val preco = precosPorClasse[classe]?.replace(",", ".")?.toDoubleOrNull() ?: 0.0
            pesoClasse * preco
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Valor total estimado:",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "R$ %.2f".format(valorTotal),
                    style = MaterialTheme.typography.headlineSmall
                )
            }
        }
    }
}