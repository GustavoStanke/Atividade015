package com.senac.atividade015

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.senac.atividade015.data.*
import com.senac.atividade015.navigation.*
import com.senac.atividade015.ui.screens.*
import com.senac.atividade015.ui.theme.Atividade015Theme
import com.senac.atividade015.ui.register.RegisterViewModel
import com.senac.atividade015.ui.register.RegisterViewModelFactory
import com.senac.atividade015.ui.login.LoginViewModel
import com.senac.atividade015.ui.login.LoginViewModelFactory
import com.senac.atividade015.ui.trips.*
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinxserialization.asConverterFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Atividade015Theme {
                AppNavigation()
            }
        }
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val context = LocalContext.current
    val database = AppDatabase.getDatabase(context)
    val userDao = database.userDao()
    val tripDao = database.tripDao()
    val photoDao = database.photoDao()

    // Configuração do Retrofit para o Gemini
    val json = Json { ignoreUnknownKeys = true }
    val retrofit = Retrofit.Builder()
        .baseUrl("https://generativelanguage.googleapis.com/")
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
    
    val geminiService = retrofit.create(GeminiService::class.java)
    val itineraryRepository = ItineraryRepository(geminiService)

    NavHost(
        navController = navController,
        startDestination = Login
    ) {
        composable<Login> {
            val loginViewModel: LoginViewModel = viewModel(
                factory = LoginViewModelFactory(userDao)
            )
            LoginScreen(
                onLoginSuccess = { userId ->
                    navController.navigate(Menu(userId)) {
                        popUpTo(Login) { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(Register)
                },
                onNavigateToForgotPassword = {
                    navController.navigate(ForgotPassword)
                },
                viewModel = loginViewModel
            )
        }
        composable<Register> {
            val registerViewModel: RegisterViewModel = viewModel(
                factory = RegisterViewModelFactory(userDao)
            )
            RegisterScreen(
                onRegisterSuccess = {
                    navController.navigate(Login) {
                        popUpTo(Login) { inclusive = true }
                    }
                },
                onNavigateBack = {
                    navController.popBackStack()
                },
                viewModel = registerViewModel
            )
        }
        composable<ForgotPassword> {
            ForgotPasswordScreen(
                onSendSuccess = {
                    navController.navigate(Login) {
                        popUpTo(Login) { inclusive = true }
                    }
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
        composable<Menu> { backStackEntry ->
            val menuRoute: Menu = backStackEntry.toRoute()
            val tripViewModel: TripViewModel = viewModel(
                factory = TripViewModelFactory(tripDao)
            )
            MenuScreen(
                userId = menuRoute.userId,
                viewModel = tripViewModel,
                onNavigateToNewTrip = {
                    navController.navigate(NewTrip(userId = menuRoute.userId))
                },
                onNavigateToMyTrips = {
                    navController.navigate(MyTrips(userId = menuRoute.userId))
                },
                onNavigateToAbout = {
                    navController.navigate(About)
                },
                onNavigateToPhotos = { tripId ->
                    navController.navigate(Photos(tripId))
                },
                onNavigateToItinerary = {
                    navController.navigate(Itinerary(userId = menuRoute.userId))
                },
                onLogout = {
                    navController.navigate(Login) {
                        popUpTo(Menu(menuRoute.userId)) { inclusive = true }
                    }
                }
            )
        }
        composable<NewTrip> { backStackEntry ->
            val route: NewTrip = backStackEntry.toRoute()
            val tripViewModel: TripViewModel = viewModel(
                factory = TripViewModelFactory(tripDao)
            )
            NewTripScreen(
                userId = route.userId,
                tripId = route.tripId,
                viewModel = tripViewModel,
                onSuccess = {
                    navController.popBackStack()
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
        composable<MyTrips> { backStackEntry ->
            val route: MyTrips = backStackEntry.toRoute()
            val tripViewModel: TripViewModel = viewModel(
                factory = TripViewModelFactory(tripDao)
            )
            MyTripsScreen(
                userId = route.userId,
                viewModel = tripViewModel,
                onEditTrip = { tripId ->
                    navController.navigate(NewTrip(userId = route.userId, tripId = tripId))
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
        composable<About> {
            AboutScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
        composable<Photos> { backStackEntry ->
            val route: Photos = backStackEntry.toRoute()
            val photosViewModel: PhotosViewModel = viewModel(
                factory = PhotosViewModelFactory(photoDao)
            )
            PhotosScreen(
                tripId = route.tripId,
                viewModel = photosViewModel,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
        composable<Itinerary> {
            val itineraryViewModel: ItineraryViewModel = viewModel(
                factory = ItineraryViewModelFactory(itineraryRepository)
            )
            ItineraryScreen(
                viewModel = itineraryViewModel,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
