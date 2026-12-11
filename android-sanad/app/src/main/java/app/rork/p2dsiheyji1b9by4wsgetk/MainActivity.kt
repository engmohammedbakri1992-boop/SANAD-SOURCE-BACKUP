package app.rork.p2dsiheyji1b9by4wsgetk

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import app.rork.p2dsiheyji1b9by4wsgetk.ui.AppVM
import app.rork.p2dsiheyji1b9by4wsgetk.ui.SanadRoot

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: AppVM = viewModel()
            SanadRoot(vm)
        }
    }
}
