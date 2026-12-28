@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.example.habisin.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.habisin.R
import com.example.habisin.ui.util.asString
import com.example.habisin.data.api.ReviewResponse
import com.example.habisin.navigation.Routes
import com.example.habisin.ui.components.HabisinTopBar
import com.example.habisin.ui.theme.HabisinColor
import com.example.habisin.ui.util.rememberValidation
import com.example.habisin.viewmodel.ReviewsViewModel

@Composable
fun ReviewsScreen(
    nav: NavHostController,
    vm: ReviewsViewModel = viewModel(),
) {
    val validation = rememberValidation()
    val reviews by vm.reviews.collectAsState()
    val query by vm.query.collectAsState()
    val ratingFilter by vm.rating.collectAsState()
    val message by vm.message.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    var editing by remember { mutableStateOf<ReviewResponse?>(null) }
    var deleting by remember { mutableStateOf<ReviewResponse?>(null) }

    val messageText = message?.asString()
    LaunchedEffect(messageText) {
        if (messageText != null) {
            snackbar.showSnackbar(messageText)
            vm.clearMessage()
        }
    }
    LaunchedEffect(Unit) { vm.load() }

    Scaffold(
        containerColor = HabisinColor.Cream,
        topBar = {
            HabisinTopBar(
                title = stringResource(R.string.reviews_title),
                onBack = { nav.popBackStack() },
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { pad ->
        LazyColumn(
            Modifier.fillMaxSize().padding(pad),
            contentPadding = PaddingValues(dimensionResource(R.dimen.space_16)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_12)),
        ) {
            item {
                Card(
                    Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(dimensionResource(R.dimen.radius_22)),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                ) {
                    Column(Modifier.padding(dimensionResource(R.dimen.space_18)), verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_6))) {
                        Text(stringResource(R.string.reviews_count, reviews.size), style = MaterialTheme.typography.titleMedium)
                        Text(stringResource(R.string.reviews_hint), style = MaterialTheme.typography.bodySmall)
                        OutlinedButton(onClick = { nav.navigate(Routes.ORDERS) }) {
                            Text(stringResource(R.string.go_to_orders))
                        }
                    }
                }
            }
            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = vm::setQuery,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.reviews_search_hint)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                )
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_8))) {
                    FilterChip(
                        selected = ratingFilter == null,
                        onClick = { vm.setRating(null) },
                        label = { Text(stringResource(R.string.rating_filter_all)) },
                    )
                    listOf(5, 4, 3).forEach { value ->
                        FilterChip(
                            selected = ratingFilter == value,
                            onClick = { vm.setRating(value) },
                            label = { Text(stringResource(R.string.rating_value, value)) },
                        )
                    }
                }
            }
            if (reviews.isEmpty()) {
                item {
                    Text(stringResource(R.string.reviews_empty), Modifier.padding(dimensionResource(R.dimen.space_8)))
                }
            }
            items(reviews, key = { it.id }) { review ->
                Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(dimensionResource(R.dimen.radius_20))) {
                    Column(Modifier.padding(dimensionResource(R.dimen.space_16)), verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_6))) {
                        Text(
                            stringResource(R.string.review_number, review.id),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            stringResource(R.string.product_fallback, review.product_id),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Text(
                            stringResource(R.string.rating_value, review.rating),
                            color = MaterialTheme.colorScheme.primary,
                        )
                        if (review.komentar.isNotBlank()) {
                            Text(review.komentar, style = MaterialTheme.typography.bodyMedium)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_8))) {
                            OutlinedButton(onClick = { editing = review }) {
                                Text(stringResource(R.string.edit))
                            }
                            OutlinedButton(onClick = { deleting = review }) {
                                Text(stringResource(R.string.delete))
                            }
                        }
                    }
                }
            }
        }
    }

    editing?.let { review ->
        var rating by remember(review.id) { mutableIntStateOf(review.rating) }
        var comment by remember(review.id) { mutableStateOf(review.komentar) }
        AlertDialog(
            onDismissRequest = { editing = null },
            title = { Text(stringResource(R.string.review_edit_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_8))) {
                    Text(stringResource(R.string.rating_value, rating))
                    Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.space_4))) {
                        (validation.ratingMin..validation.ratingMax).forEach { value ->
                            TextButton(onClick = { rating = value }) { Text(value.toString()) }
                        }
                    }
                    OutlinedTextField(
                        value = comment,
                        onValueChange = { value ->
                            if (value.length <= validation.reviewCommentMaxLength) comment = value
                        },
                        label = { Text(stringResource(R.string.comment)) },
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    vm.update(review.id, rating, comment)
                    editing = null
                }) { Text(stringResource(R.string.save)) }
            },
            dismissButton = {
                TextButton(onClick = { editing = null }) { Text(stringResource(R.string.cancel)) }
            },
        )
    }

    deleting?.let { review ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text(stringResource(R.string.review_delete_title)) },
            text = { Text(stringResource(R.string.review_delete_body)) },
            confirmButton = {
                Button(onClick = {
                    vm.delete(review.id)
                    deleting = null
                }) { Text(stringResource(R.string.delete)) }
            },
            dismissButton = {
                TextButton(onClick = { deleting = null }) { Text(stringResource(R.string.cancel)) }
            },
        )
    }
}

// Habisin: feat(reviewsscreen): add state handling

// Habisin: feat(reviewsscreen): add screen integration

// Habisin: feat(reviewsscreen): refine error handling

// Habisin: feat(reviewsscreen): refine loading state

// Habisin: feat(reviewsscreen): complete feature wiring
