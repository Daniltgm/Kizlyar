package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.JobSeeker
import com.example.data.JobVacancy
import com.example.viewmodel.MainViewModel

@Composable
fun JobsScreen(
    viewModel: MainViewModel
) {
    var selectedTab by remember { mutableStateOf(0) } // 0 = Vacancies, 1 = Job Seekers
    val vacancies by viewModel.jobVacancies.collectAsState(emptyList())
    val resumes by viewModel.jobResumes.collectAsState(emptyList())

    var showPostVacancyDialog by remember { mutableStateOf(false) }
    var showPostResumeDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Tab Selector Row
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("Vacancies (Jobs)", fontSize = 14.sp, fontWeight = FontWeight.Bold) }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("Resumes (Seekers)", fontSize = 14.sp, fontWeight = FontWeight.Bold) }
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            if (selectedTab == 0) {
                // Vacancies Tab List
                if (vacancies.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No active job vacancies", color = Color.Gray)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp)
                            .testTag("vacancies_list"),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(vacancies, key = { it.id }) { vacancy ->
                            VacancyItemCard(vacancy = vacancy, onDelete = {
                                viewModel.deleteVacancy(vacancy)
                            })
                        }
                        item { Spacer(modifier = Modifier.height(64.dp)) }
                    }
                }

                // Floating Action Button
                FloatingActionButton(
                    onClick = { showPostVacancyDialog = true },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(24.dp)
                        .testTag("post_vacancy_fab"),
                    containerColor = MaterialTheme.colorScheme.primary
                ) {
                    Icon(Icons.Default.AddBusiness, contentDescription = "Post Job", tint = Color.White)
                }
            } else {
                // Job Seekers Tab List
                if (resumes.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No active job seekers profiles", color = Color.Gray)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp)
                            .testTag("resumes_list"),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(resumes, key = { it.id }) { resume ->
                            ResumeItemCard(resume = resume, onDelete = {
                                viewModel.deleteResume(resume)
                            })
                        }
                        item { Spacer(modifier = Modifier.height(64.dp)) }
                    }
                }

                // Floating Action Button
                FloatingActionButton(
                    onClick = { showPostResumeDialog = true },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(24.dp)
                        .testTag("post_resume_fab"),
                    containerColor = MaterialTheme.colorScheme.secondary
                ) {
                    Icon(Icons.Default.ContactPage, contentDescription = "Publish Resume", tint = Color.White)
                }
            }
        }
    }

    // Post Vacancy Builder Form Dialog
    if (showPostVacancyDialog) {
        PostVacancyDialog(
            onSubmit = { title, comp, desc, sal, exp, emp, sch, ben, ph, tg, loc ->
                viewModel.postVacancy(title, comp, desc, sal, exp, emp, sch, ben, ph, tg, loc)
                showPostVacancyDialog = false
            },
            onDismiss = { showPostVacancyDialog = false }
        )
    }

    // Post Resume Builder Form Dialog
    if (showPostResumeDialog) {
        PostResumeDialog(
            onSubmit = { title, name, skills, sal, exp, edu, ph, tg ->
                viewModel.postResume(title, name, skills, sal, exp, edu, ph, tg)
                showPostResumeDialog = false
            },
            onDismiss = { showPostResumeDialog = false }
        )
    }
}

@Composable
fun VacancyItemCard(
    vacancy: JobVacancy,
    onDelete: () -> Unit
) {
    val context = LocalContext.current

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { /* expand / click action */ }
            .shadow(4.dp, shape = RoundedCornerShape(24.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text(vacancy.title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    Text(vacancy.company, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                }
                Text(
                    vacancy.salary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Badges Row
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                BadgeChip(text = vacancy.experience, color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f), textColor = MaterialTheme.colorScheme.secondary)
                BadgeChip(text = vacancy.employmentType, color = Color.Gray.copy(alpha = 0.15f), textColor = Color.DarkGray)
                BadgeChip(text = vacancy.schedule, color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f), textColor = MaterialTheme.colorScheme.primary)
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(vacancy.description, fontSize = 13.sp, color = Color.Gray, maxLines = 3)

            Spacer(modifier = Modifier.height(8.dp))

            if (vacancy.benefits.isNotEmpty()) {
                Text(
                    text = "Benefits: ${vacancy.benefits}",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${vacancy.contactPhone}"))
                        context.startActivity(dialIntent)
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Icon(Icons.Default.Phone, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Call", fontSize = 12.sp)
                }

                OutlinedButton(
                    onClick = {
                        val tgIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/${vacancy.telegram}"))
                        context.startActivity(tgIntent)
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Telegram", fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
fun ResumeItemCard(
    resume: JobSeeker,
    onDelete: () -> Unit
) {
    val context = LocalContext.current

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f)),
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, shape = RoundedCornerShape(24.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text(resume.title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    Text(resume.name, fontSize = 13.sp, color = Color.Gray)
                }
                Text(
                    resume.expectedSalary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text("Skills / Focus Area:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
            // Skills as commas list
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                resume.skills.split(",").take(3).forEach { skill ->
                    BadgeChip(text = skill.trim(), color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.1f), textColor = MaterialTheme.colorScheme.secondary)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(resume.experience, fontSize = 13.sp, color = Color.Gray)

            Spacer(modifier = Modifier.height(6.dp))

            Text("Education: ${resume.education}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)

            Spacer(modifier = Modifier.height(14.dp))

            // Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${resume.contactPhone}")))
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                ) {
                    Icon(Icons.Default.Phone, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Call Candidate", fontSize = 12.sp)
                }

                OutlinedButton(
                    onClick = {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/${resume.telegram}")))
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Telegram", fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
fun BadgeChip(text: String, color: Color, textColor: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(color)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(text, color = textColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}

// --- SUBMISSION DIALOGS ---

@Composable
fun PostVacancyDialog(
    onSubmit: (title: String, company: String, description: String, salary: String, experience: String, employmentType: String, schedule: String, benefits: String, phone: String, telegram: String, location: String) -> Unit,
    onDismiss: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var company by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var salary by remember { mutableStateOf("") }
    var experience by remember { mutableStateOf("No experience") }
    var employmentType by remember { mutableStateOf("Full-time") }
    var schedule by remember { mutableStateOf("Day shift") }
    var benefits by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var telegram by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }

    val context = LocalContext.current

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Post a New Job Vacancy", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)

                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Vacancy Title *") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = company, onValueChange = { company = it }, label = { Text("Company Name *") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = salary, onValueChange = { salary = it }, label = { Text("Salary (e.g. 45,000 RUB)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Job Description *") }, minLines = 3, modifier = Modifier.fillMaxWidth())

                // Exp Dropdown selector
                OutlinedTextField(value = experience, onValueChange = { experience = it }, label = { Text("Required Experience") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = employmentType, onValueChange = { employmentType = it }, label = { Text("Employment Type") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = schedule, onValueChange = { schedule = it }, label = { Text("Schedule") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = benefits, onValueChange = { benefits = it }, label = { Text("Company Benefits") }, modifier = Modifier.fillMaxWidth())

                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Contact Phone *") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = telegram, onValueChange = { telegram = it }, label = { Text("Telegram Username") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = location, onValueChange = { location = it }, label = { Text("Address / Location") }, modifier = Modifier.fillMaxWidth())

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Button(
                        onClick = {
                            if (title.isBlank() || company.isBlank() || description.isBlank() || phone.isBlank()) {
                                Toast.makeText(context, "Please fill in all starred fields.", Toast.LENGTH_SHORT).show()
                            } else {
                                onSubmit(title, company, description, salary, experience, employmentType, schedule, benefits, phone, telegram, location)
                            }
                        }
                    ) { Text("Publish Job") }
                }
            }
        }
    }
}

@Composable
fun PostResumeDialog(
    onSubmit: (title: String, name: String, skills: String, expectedSalary: String, experience: String, education: String, phone: String, telegram: String) -> Unit,
    onDismiss: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var skills by remember { mutableStateOf("") }
    var expectedSalary by remember { mutableStateOf("") }
    var experience by remember { mutableStateOf("") }
    var education by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var telegram by remember { mutableStateOf("") }

    val context = LocalContext.current

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Publish Candidate Resume", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)

                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Resume Title *") }, placeholder = { Text("e.g. Sales Consultant") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Candidate Full Name *") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = skills, onValueChange = { skills = it }, label = { Text("Core Skills * (Comma separated)") }, placeholder = { Text("Accounting, 1C, Excel") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = expectedSalary, onValueChange = { expectedSalary = it }, label = { Text("Expected Salary") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = experience, onValueChange = { experience = it }, label = { Text("Experience Details *") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = education, onValueChange = { education = it }, label = { Text("Education Details") }, modifier = Modifier.fillMaxWidth())

                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Contact Phone *") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = telegram, onValueChange = { telegram = it }, label = { Text("Telegram Username") }, modifier = Modifier.fillMaxWidth())

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Button(
                        onClick = {
                            if (title.isBlank() || name.isBlank() || skills.isBlank() || experience.isBlank() || phone.isBlank()) {
                                Toast.makeText(context, "Please fill in all starred fields.", Toast.LENGTH_SHORT).show()
                            } else {
                                onSubmit(title, name, skills, expectedSalary, experience, education, phone, telegram)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                    ) { Text("Publish Resume") }
                }
            }
        }
    }
}
