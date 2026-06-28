package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.viewmodel.KarteefyViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoFindsScreen(
    viewModel: KarteefyViewModel
) {
    val products by viewModel.products.collectAsState()
    var currentVideoIndex by remember { mutableIntStateOf(0) }

    // Video reviews list
    val reviews = listOf(
        Pair("Premium Saree Lookbook Review", "https://images.unsplash.com/photo-1610030470298-40b3b1149635?w=500&auto=format&fit=crop&q=60"),
        Pair("Casual Korean Top Tryon Haul", "https://images.unsplash.com/photo-1515886657613-9f3515b0c78f?w=500&auto=format&fit=crop&q=60"),
        Pair("Designer Party Kurti Embroidery", "https://images.unsplash.com/photo-1610030469983-98e550d6193c?w=500&auto=format&fit=crop&q=60")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black) // Dark ambient vibe for video play
    ) {
        TopAppBar(
            title = { Text("Video Finds", fontWeight = FontWeight.Bold, color = Color.White) },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Black),
            actions = {
                IconButton(onClick = {}) {
                    Icon(Icons.Default.Share, contentDescription = "Share Feed", tint = Color.White)
                }
            }
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            // Simulated video canvas background
            AsyncImage(
                model = reviews[currentVideoIndex].second,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Transparent dark overlay
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.3f),
                                Color.Black.copy(alpha = 0.85f)
                            )
                        )
                    )
            )

            // Video Play/Pause Indicator Overlay
            Icon(
                Icons.Default.PlayCircle,
                contentDescription = "Playing Review",
                tint = Color.White.copy(alpha = 0.6f),
                modifier = Modifier
                    .size(72.dp)
                    .align(Alignment.Center)
            )

            // Right column action panel
            Column(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 16.dp, bottom = 80.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    IconButton(
                        onClick = {},
                        modifier = Modifier.background(Color.White.copy(alpha = 0.2f), CircleShape)
                    ) {
                        Icon(Icons.Default.Favorite, contentDescription = "Like", tint = Color.White)
                    }
                    Text("14.2K", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    IconButton(
                        onClick = {},
                        modifier = Modifier.background(Color.White.copy(alpha = 0.2f), CircleShape)
                    ) {
                        Icon(Icons.Default.Comment, contentDescription = "Comment", tint = Color.White)
                    }
                    Text("842", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    IconButton(
                        onClick = {
                            currentVideoIndex = (currentVideoIndex + 1) % reviews.size
                        },
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.primary, CircleShape)
                            .testTag("next_video_button")
                    ) {
                        Icon(Icons.Default.DoubleArrow, contentDescription = "Next Video", tint = Color.White)
                    }
                    Text("Next", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }

            // Bottom description & product buyout tag card
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp)
                    .fillMaxWidth(0.8f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "@style_influencer_india",
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontSize = 15.sp
                )

                Text(
                    text = reviews[currentVideoIndex].first + " - Super soft texture and gorgeous colors. High recommendation!",
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 12.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                // Featured Product Tag buy-card!
                if (products.isNotEmpty()) {
                    val matchingProd = products[currentVideoIndex % products.size]
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.addToCart(matchingProd) }
                            .testTag("video_tag_product"),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            AsyncImage(
                                model = matchingProd.imageUrl,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(45.dp)
                                    .clip(RoundedCornerShape(8.dp))
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(matchingProd.name, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("₹${matchingProd.price.toInt()} (${matchingProd.discount})", fontWeight = FontWeight.Black, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                            }
                            IconButton(
                                onClick = { viewModel.addToCart(matchingProd) },
                                colors = IconButtonDefaults.iconButtonColors(containerColor = MaterialTheme.colorScheme.primary),
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Add", tint = Color.White, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}
