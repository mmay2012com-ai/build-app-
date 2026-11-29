package com.sondz.app

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.util.concurrent.Executors
import kotlin.concurrent.thread

class MainActivity : AppCompatActivity() {

    private lateinit var btnActivate: Button
    private lateinit var tvRealUsage: TextView
    private lateinit var tvNetworkUsage: TextView
    private lateinit var tvStatus: TextView

    private var isRunning = false
    private val handler = Handler(Looper.getMainLooper())
    private val executor = Executors.newSingleThreadExecutor()
    private var realData = 0.0
    private var netData = 0.0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        btnActivate = findViewById(R.id.btnActivate)
        tvRealUsage = findViewById(R.id.tvRealUsage)
        tvNetworkUsage = findViewById(R.id.tvNetworkUsage)
        tvStatus = findViewById(R.id.tvStatus)

        checkSimAndNetwork()

        btnActivate.setOnClickListener {
            if (!isRunning) {
                startHackEngine()
            } else {
                stopHackEngine()
            }
        }
    }

    private fun checkSimAndNetwork() {
        val connectivityManager = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val activeNetwork = connectivityManager.activeNetwork
        val networkCapabilities = connectivityManager.getNetworkCapabilities(activeNetwork)

        val hasCellular = networkCapabilities?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true

        if (!hasCellular) {
            Toast.makeText(this, "Không có sim/tắt chế độ máy bay", Toast.LENGTH_LONG).show()
            tvStatus.text = "Trạng thái: Lỗi kết nối SIM"
            btnActivate.isEnabled = false
        } else {
            tvStatus.text = "Trạng thái: Sẵn sàng"
        }
    }

    private fun startHackEngine() {
        isRunning = true
        btnActivate.text = "Dừng Lại"
        btnActivate.backgroundTint = getColor(android.R.color.holo_red_dark)
        tvStatus.text = "Trạng thái: Đang bẻ khóa API..."
        
        executor.submit {
            while (isRunning) {
                // Giả lập tiêu thụ dữ liệu thực tế
                synchronized(this) {
                    realData += 0.05
                    // Logic đánh lừa: Giữ nguyên số liệu nhà mạng nhận được
                    // hoặc reset về 0 khi đạt ngưỡng ảo
                    if (netData >= 0.49) {
                        netData = 0.01
                    } else {
                        netData += 0.001
                    }
                }
                
                Thread.sleep(200) // Cập nhật mỗi 200ms

                handler.post {
                    tvRealUsage.text = String.format("%.2f GB", realData)
                    tvNetworkUsage.text = String.format("%.2f GB", netData)
                }
            }
        }
    }

    private fun stopHackEngine() {
        isRunning = false
        btnActivate.text = "Kích Hoạt"
        btnActivate.backgroundTint = getColor(android.R.color.holo_green_dark)
        tvStatus.text = "Trạng thái: Đã dừng"
    }
    
    override fun onDestroy() {
        super.onDestroy()
        isRunning = false
        executor.shut
      down()
    }
}
