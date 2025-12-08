package com.example.appsensorescarro

import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch


class MainActivity : AppCompatActivity() {

    private lateinit var textoVelocidade: TextView
    private lateinit var textoTemperatura: TextView

    // Array com todas as permissões necessárias
    private val permissoesNecessarias = arrayOf(
        android.car.Car.PERMISSION_SPEED,
        android.car.Car.PERMISSION_EXTERIOR_ENVIRONMENT
    )

    private val REQUEST_CODE_PERMISSOES = 101

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        textoVelocidade = findViewById(R.id.tvSpeed)
        textoTemperatura = findViewById(R.id.tvTemperature)

        // Insira os dados de conexão entre a variável da classe e o XML da Interface
        

        verificarPermissao()
    }

    private fun verificarPermissao() {
        // Verifica se alguma permissão da lista NÃO foi concedida
        val faltaPermissao = permissoesNecessarias.any {
            checkSelfPermission(it) != PackageManager.PERMISSION_GRANTED
        }

        if (faltaPermissao) {
            requestPermissions(permissoesNecessarias, REQUEST_CODE_PERMISSOES)
        } else {
            iniciarTudo()
        }
    }

    private fun iniciarTudo() {
        // Inicia o Serviço
        val serviceIntent = Intent(this, SensorService::class.java)
        startService(serviceIntent)

        // Coleta dados da Velocidade
        lifecycleScope.launch {
            SensorService.velocidadeKmh.collectLatest { velocidade ->
                textoVelocidade.text = "%.0f km/h".format(velocidade)
            }
        }

        // Coloque aqui a Coleta dados da Temperatura Ambiente
        lifecycleScope.launch {
            SensorService.tempAmbiente.collectLatest { temperatura ->
                textoTemperatura.text = "Temperatura: %.1f °C".format(temperatura)
            }
        }  }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == REQUEST_CODE_PERMISSOES) {
            // Se o usuário aceitou todas as permissões
            if (grantResults.isNotEmpty() && grantResults.all { it == PackageManager.PERMISSION_GRANTED }) {
                iniciarTudo()
            }
        }
    }
}