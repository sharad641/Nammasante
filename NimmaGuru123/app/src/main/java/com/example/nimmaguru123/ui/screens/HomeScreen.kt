package com.example.nimmaguru123.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nimmaguru123.data.local.MentorEntity
import com.example.nimmaguru123.ui.components.*
import com.example.nimmaguru123.ui.theme.BlueGradient
import com.example.nimmaguru123.ui.theme.GreenGradient
import com.example.nimmaguru123.ui.theme.AccentYellow
import com.example.nimmaguru123.ui.viewmodel.MentorViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    viewModel: MentorViewModel,
    darkMode: Boolean,
    onToggleTheme: () -> Unit,
    onNavigateToMentors: () -> Unit,
    onNavigateToBecomeGuru: () -> Unit,
    onAdminAccess: () -> Unit = {},
    onMentorClick: (MentorEntity) -> Unit = {}
) {
    val mentors by viewModel.mentors.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()

    // Filter featured mentors
    val featuredMentors = remember(mentors) {
        mentors.take(5)
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(bottom = 32.dp)
        ) {
            item {
                HomeHeader(onToggleTheme, darkMode, onAdminAccess)
            }

            item {
                AppTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.updateSearchQuery(it) },
                    label = "Search",
                    placeholder = "Search for mentors or subjects...",
                    leadingIcon = Icons.Default.Search,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
                )
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
                HeroBanner(onNavigateToMentors)
            }

            item {
                Spacer(modifier = Modifier.height(32.dp))
                StatsSection(mentorCount = mentors.size)
            }

            item {
                Spacer(modifier = Modifier.height(32.dp))
                Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                    SectionTitle(title = "Explore Categories")
                    CategoryChips { category ->
                        viewModel.updateCategory(category)
                        onNavigateToMentors()
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(32.dp))
                if (featuredMentors.isNotEmpty()) {
                    FeaturedMentorsPager(
                        mentors = featuredMentors,
                        onNavigateToMentors = onNavigateToMentors,
                        onMentorClick = onMentorClick
                    )
                } else {
                    FeaturedPlaceholder(onNavigateToMentors)
                }
            }

            item {
                Spacer(modifier = Modifier.height(32.dp))
                BecomeGuruBanner(onNavigateToBecomeGuru)
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HomeHeader(
    onToggleTheme: () -> Unit,
    darkMode: Boolean,
    onAdminAccess: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 24.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.combinedClickable(
                onClick = { },
                onLongClick = { onAdminAccess() }
            )
        ) {
            Text(
                text = "Welcome back,",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Nimma Guru",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        Switch(
            checked = darkMode,
            onCheckedChange = { onToggleTheme() },
            thumbContent = {
                Icon(
                    imageVector = if (darkMode) Icons.Default.DarkMode else Icons.Default.LightMode,
                    contentDescription = null,
                    modifier = Modifier.size(SwitchDefaults.IconSize)
                )
            }
        )
    }
}

@Composable
private fun HeroBanner(onNavigateToMentors: () -> Unit) {
    AppCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        elevation = 4.dp,
        onClick = onNavigateToMentors
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(BlueGradient))
                .padding(28.dp)
        ) {
            Column {
                Text(
                    text = "Find Your Ideal\nMentor Today",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    lineHeight = 36.sp
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Connect with experts from your community and level up your skills.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.85f)
                )
                Spacer(modifier = Modifier.height(24.dp))
                
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Explore Mentors",
                            color = BlueGradient[0],
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = BlueGradient[0],
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatsSection(mentorCount: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        DashboardStatCard(
            modifier = Modifier.weight(1f),
            title = "Active Mentors",
            value = if (mentorCount > 0) "$mentorCount+" else "150+",
            icon = Icons.Default.Groups,
            color = MaterialTheme.colorScheme.primary
        )
        DashboardStatCard(
            modifier = Modifier.weight(1f),
            title = "Student Growth",
            value = "2.5k+",
            icon = Icons.AutoMirrored.Filled.TrendingUp,
            color = MaterialTheme.colorScheme.secondary
        )
    }
}

@Composable
private fun CategoryChips(onCategoryClick: (String) -> Unit) {
    val categories = listOf("Technology", "Agriculture", "Business", "Education", "Arts")
    LazyRow(
        contentPadding = PaddingValues(top = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(categories) { category ->
            FilterChip(
                selected = false,
                onClick = { onCategoryClick(category) },
                label = { Text(category) },
                shape = RoundedCornerShape(12.dp),
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                )
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FeaturedMentorsPager(
    mentors: List<MentorEntity>,
    onNavigateToMentors: () -> Unit,
    onMentorClick: (MentorEntity) -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SectionTitle(title = "Featured Gurus")
            TextButton(onClick = onNavigateToMentors) {
                Text("See All", style = MaterialTheme.typography.labelLarge)
            }
        }
        
        val pagerState = rememberPagerState(pageCount = { mentors.size })
        
        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(horizontal = 24.dp),
            pageSpacing = 16.dp,
            modifier = Modifier.fillMaxWidth()
        ) { page ->
            MentorPreviewCard(
                mentor = mentors[page], 
                onClick = { onMentorClick(mentors[page]) },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun FeaturedPlaceholder(onNavigateToMentors: () -> Unit) {
    Column(modifier = Modifier.padding(horizontal = 24.dp)) {
        SectionTitle(title = "Featured Gurus")
        Spacer(modifier = Modifier.height(12.dp))
        AppCard(
            modifier = Modifier.fillMaxWidth(),
            onClick = onNavigateToMentors
        ) {
            Row(modifier = Modifier.padding(24.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Stars, null, tint = AccentYellow, modifier = Modifier.size(32.dp))
                Spacer(modifier = Modifier.width(16.dp))
                Text("Join as a Guru to get featured!", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun MentorPreviewCard(mentor: MentorEntity, onClick: () -> Unit, modifier: Modifier = Modifier) {
    AppCard(modifier = modifier, elevation = 2.dp, onClick = onClick) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(64.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Person, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(mentor.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(mentor.subject, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                    Icon(Icons.Default.Star, null, tint = AccentYellow, modifier = Modifier.size(14.dp))
                    Text(" 4.9", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun BecomeGuruBanner(onNavigateToBecomeGuru: () -> Unit) {
    AppCard(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
        onClick = onNavigateToBecomeGuru
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().background(Brush.horizontalGradient(GreenGradient)).padding(24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Want to guide others?", style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Bold)
                Text("Share your expertise and grow.", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.9f))
            }
            IconButton(
                onClick = onNavigateToBecomeGuru,
                modifier = Modifier.size(52.dp).clip(CircleShape).background(Color.White)
            ) {
                Icon(Icons.Default.Add, "Become a Guru", tint = GreenGradient[0], modifier = Modifier.size(28.dp))
            }
        }
    }
}
