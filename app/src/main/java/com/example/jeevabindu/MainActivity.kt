package com.example.jeevabindu

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

// 1. Data Models
data class Donor(
    val name: String,
    val bloodGroup: String,
    val location: String,
    val age: Int,
    var lastDonationDate: LocalDate?,
    var available: Boolean = true
) {
    val isEligible: Boolean
        get() {
            if (lastDonationDate == null) return true
            val daysSince = ChronoUnit.DAYS.between(lastDonationDate, LocalDate.now())
            return daysSince >= 90
        }

    val nextEligibleDate: LocalDate?
        get() = lastDonationDate?.plusDays(90)
}

data class EmergencyRequest(
    val id: Int,
    val bloodGroup: String,
    val hospitalName: String,
    val location: String,
    val timestamp: String,
    var isResponded: Boolean = false,
    var respondedBy: String? = null
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation()
                }
            }
        }
    }
}

// Global State Simulation (Simulating Firebase Realtime Database)
object AppState {
    val donors = mutableStateListOf(
        Donor("John Doe", "O-", "Taluka Center", 28, LocalDate.now().minusDays(100)),
        Donor("Jane Smith", "A+", "East Village", 34, LocalDate.now().minusDays(45)),
        Donor("Bob Johnson", "B-", "West Panchayat", 40, null),
        Donor("Alice Brown", "O-", "North Town", 25, LocalDate.now().minusDays(10)),
        Donor("Rahul Verma", "A-", "East Village", 29, LocalDate.now().minusDays(120)),
        Donor("Suresh Raina", "B+", "Taluka Center", 31, null),
        Donor("Anita Desai", "O+", "West Panchayat", 27, LocalDate.now().minusDays(30)),
        Donor("Vikram Singh", "AB+", "North Town", 35, LocalDate.now().minusDays(200)),
        Donor("Meera Nair", "AB-", "East Village", 24, null)
    )
    val emergencies = mutableStateListOf<EmergencyRequest>()
    val notifications = mutableStateListOf<String>()
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "login") {
        composable("login") { LoginScreen(navController) }
        composable("register") { RegistrationScreen(navController) }
        composable("main") { MainScreen(navController) }
        composable("post_emergency") { PostEmergencyScreen(navController) }
    }
}

@Composable
fun LoginScreen(navController: NavController) {
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(100.dp)
                .background(Color.Red, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Favorite, contentDescription = null, tint = Color.White, modifier = Modifier.size(50.dp))
        }
        
        Spacer(Modifier.height(24.dp))
        
        Text("Jeeva-Bindu", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.ExtraBold, color = Color.Red)
        Text("Save Lives, Locally", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
        
        Spacer(Modifier.height(32.dp))
        
        OutlinedTextField(
            value = phone,
            onValueChange = { phone = it },
            label = { Text("Phone Number") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )
        
        Spacer(Modifier.height(16.dp))
        
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )
        
        Spacer(Modifier.height(32.dp))
        
        Button(
            onClick = { navController.navigate("main") },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("LOGIN", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        }
        
        TextButton(onClick = { navController.navigate("register") }) {
            Text("Don't have an account? Sign Up", color = Color.Red)
        }
    }
}

@Composable
fun RegistrationScreen(navController: NavController) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var bloodGroup by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Create Account", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = Color.Red)
        Text("Join the community of lifesavers", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
        
        Spacer(Modifier.height(32.dp))
        
        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone Number") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(value = age, onValueChange = { age = it }, label = { Text("Age") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(value = bloodGroup, onValueChange = { bloodGroup = it }, label = { Text("Blood Group (e.g. O-)") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(value = location, onValueChange = { location = it }, label = { Text("Location (Town/Panchayat)") }, modifier = Modifier.fillMaxWidth())
        
        Spacer(Modifier.height(32.dp))
        
        Button(
            onClick = { 
                AppState.donors.add(Donor(name, bloodGroup, location, age.toIntOrNull() ?: 0, null))
                navController.navigate("main") 
            },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
        ) {
            Text("REGISTER", fontWeight = FontWeight.Bold)
        }
        
        TextButton(onClick = { navController.popBackStack() }) {
            Text("Already have an account? Login", color = Color.Red)
        }
    }
}

@Composable
fun MainScreen(navController: NavController) {
    var selectedTab by remember { mutableIntStateOf(0) }
    
    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Dashboard, null) },
                    label = { Text("Home") }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.Search, null) },
                    label = { Text("Search") }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { 
                        BadgedBox(badge = { if (AppState.emergencies.size > 0) Badge { Text(AppState.emergencies.size.toString()) } }) {
                            Icon(Icons.Default.Notifications, null)
                        }
                    },
                    label = { Text("Alerts") }
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(Icons.Default.Person, null) },
                    label = { Text("Profile") }
                )
            }
        }
    ) { padding ->
        Box(Modifier.padding(padding)) {
            when (selectedTab) {
                0 -> HomeDashboard(navController)
                1 -> DonorSearchInterface()
                2 -> NotificationScreen()
                3 -> ProfileScreen(navController)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeDashboard(navController: NavController) {
    val scope = rememberCoroutineScope()
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Jeeva-Bindu Dashboard", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Red, titleContentColor = Color.White)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate("post_emergency") },
                containerColor = Color.Red,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = "Post Emergency")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp)) {
            Text("Live Emergencies", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            
            if (AppState.emergencies.isEmpty()) {
                Box(Modifier.fillMaxWidth().height(100.dp).background(Color(0xFFF5F5F5), RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                    Text("No active emergencies at the moment.", color = Color.Gray)
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(AppState.emergencies) { emergency ->
                        EmergencyCard(emergency) {
                            emergency.isResponded = true
                            emergency.respondedBy = "Me"
                        }
                    }
                }
            }
            
            Spacer(Modifier.height(24.dp))
            
            Text("Quick Actions", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))
            
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                ActionCard("Nearby Donors", Icons.Default.LocationOn, Color(0xFFE3F2FD), Color(0xFF1976D2), Modifier.weight(1f))
                ActionCard("My Donations", Icons.Default.History, Color(0xFFF1F8E9), Color(0xFF388E3C), Modifier.weight(1f))
            }
        }
    }
}

@Composable
fun ActionCard(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector, bgColor: Color, iconColor: Color, modifier: Modifier) {
    Card(modifier = modifier.height(100.dp), colors = CardDefaults.cardColors(containerColor = bgColor)) {
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Icon(icon, null, tint = iconColor)
            Text(title, fontWeight = FontWeight.Medium, color = iconColor, fontSize = 14.sp)
        }
    }
}

@Composable
fun DonorSearchInterface() {
    var selectedFilter by remember { mutableStateOf("All") }
    val bloodGroups = listOf("All", "A+", "A-", "B+", "B-", "O+", "O-", "AB+", "AB-")
    
    Column(Modifier.fillMaxSize()) {
        Text("Search Donors", modifier = Modifier.padding(16.dp), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        
        ScrollableTabRow(
            selectedTabIndex = bloodGroups.indexOf(selectedFilter),
            edgePadding = 16.dp,
            containerColor = Color.Transparent,
            divider = {}
        ) {
            bloodGroups.forEach { group ->
                Tab(selected = selectedFilter == group, onClick = { selectedFilter = group }, text = { Text(group) })
            }
        }

        val filteredDonors = if (selectedFilter == "All") AppState.donors else AppState.donors.filter { it.bloodGroup == selectedFilter }

        LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(filteredDonors) { donor ->
                DonorCard(donor)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostEmergencyScreen(navController: NavController) {
    var bloodGroup by remember { mutableStateOf("") }
    var hospital by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Request Emergency Blood") },
                navigationIcon = { IconButton(onClick = { navController.popBackStack() }) { Icon(Icons.Default.ArrowBack, null) } }
            )
        }
    ) { padding ->
        Column(Modifier.padding(padding).padding(24.dp).fillMaxSize()) {
            Text("Emergency Details", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.Red)
            Spacer(Modifier.height(24.dp))
            
            OutlinedTextField(value = bloodGroup, onValueChange = { bloodGroup = it }, label = { Text("Blood Group Needed") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(16.dp))
            OutlinedTextField(value = hospital, onValueChange = { hospital = it }, label = { Text("Hospital Name") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(16.dp))
            OutlinedTextField(value = location, onValueChange = { location = it }, label = { Text("Location") }, modifier = Modifier.fillMaxWidth())
            
            Spacer(Modifier.weight(1f))
            
            Button(
                onClick = {
                    val newReq = EmergencyRequest(AppState.emergencies.size + 1, bloodGroup, hospital, location, "Just Now")
                    AppState.emergencies.add(0, newReq)
                    AppState.notifications.add(0, "EMERGENCY: $bloodGroup required at $hospital")
                    navController.popBackStack()
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
            ) {
                Text("BROADCAST ALERT", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun NotificationScreen() {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Notifications & Alerts", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(16.dp))
        
        if (AppState.notifications.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No recent alerts.", color = Color.Gray)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(AppState.notifications) { note ->
                    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3F3))) {
                        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Warning, contentDescription = null, tint = Color.Red)
                            Spacer(Modifier.width(16.dp))
                            Text(note, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileScreen(navController: NavController) {
    var isAvailable by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(100.dp).clip(CircleShape).background(Color(0xFFEEEEEE)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(60.dp), tint = Color.Gray)
        }
        
        Spacer(Modifier.height(16.dp))
        
        Text("Pradeep Kumar", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("Verified Volunteer", color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
        
        Spacer(Modifier.height(24.dp))
        
        // Donor Availability Status Interface
        Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = if (isAvailable) Color(0xFFE8F5E9) else Color(0xFFF5F5F5))) {
            Row(Modifier.padding(16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("Availability Status", fontWeight = FontWeight.Bold)
                    Text(if (isAvailable) "Ready to Donate" else "Currently Unavailable", fontSize = 12.sp)
                }
                Switch(checked = isAvailable, onCheckedChange = { isAvailable = it })
            }
        }

        Spacer(Modifier.height(16.dp))
        
        ProfileItem("Blood Group", "O Negative")
        ProfileItem("Location", "Taluka Center")
        ProfileItem("Last Donated", "12 Oct 2024")
        
        Spacer(Modifier.weight(1f))
        
        Button(
            onClick = { navController.navigate("login") { popUpTo("main") { inclusive = true } } },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Gray)
        ) {
            Text("LOGOUT")
        }
    }
}

@Composable
fun ProfileItem(label: String, value: String) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Text(label, fontSize = 12.sp, color = Color.Gray)
        Text(value, fontSize = 18.sp, fontWeight = FontWeight.Medium)
        HorizontalDivider(modifier = Modifier.padding(top = 8.dp))
    }
}

@Composable
fun EmergencyCard(emergency: EmergencyRequest, onComing: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
        border = BorderStroke(1.dp, Color.Red),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(40.dp).background(Color.Red, RoundedCornerShape(20.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(emergency.bloodGroup, color = Color.White, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("Urgent Requirement", fontWeight = FontWeight.Bold, color = Color.Red)
                    Text("${emergency.hospitalName} • ${emergency.location}", fontSize = 12.sp)
                }
            }
            Spacer(Modifier.height(12.dp))
            if (emergency.isResponded) {
                Button(onClick = {}, enabled = false, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Color.Gray)) {
                    Text("Donor is on the way")
                }
            } else {
                Button(onClick = onComing, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Color.Red)) {
                    Text("I'M COMING", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun DonorCard(donor: Donor) {
    Card(
        elevation = CardDefaults.cardElevation(2.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text(donor.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color.Gray)
                        Text(donor.location, fontSize = 12.sp, color = Color.Gray)
                    }
                }
                Text(donor.bloodGroup, style = MaterialTheme.typography.headlineSmall, color = Color.Red, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth().background(if (donor.isEligible) Color(0xFFE8F5E9) else Color(0xFFFFF3E0), RoundedCornerShape(8.dp)).padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Info, contentDescription = null, tint = if (donor.isEligible) Color(0xFF2E7D32) else Color(0xFFEF6C00), modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(8.dp))
                if (donor.isEligible) {
                    Text("Ready To Donate", color = Color(0xFF2E7D32), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                } else {
                    val daysRemaining = 90 - ChronoUnit.DAYS.between(donor.lastDonationDate, LocalDate.now())
                    Text("Eligible in $daysRemaining days", color = Color(0xFFEF6C00), fontSize = 12.sp)
                }
            }
            if (donor.isEligible) {
                Spacer(Modifier.height(8.dp))
                Button(onClick = { /* Contact */ }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))) {
                    Text("CONTACT VOLUNTEER")
                }
            }
        }
    }
}
