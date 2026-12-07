package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.OnlineMatchRepository
import com.example.data.SmokeOffRepository
import com.example.engine.GameMode
import com.example.engine.PlayerSlot
import com.example.engine.SmokeOffScoring
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.signOut
import com.example.ui.components.BlacklightAmbientBackdrop
import com.example.ui.components.BlacklightLoungeBottomBar
import com.example.ui.screens.CollectionBinderScreen
import com.example.ui.screens.DeckBuilderScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PackOpeningScreen
import com.example.ui.screens.PlayfieldScreen
import com.example.ui.screens.RulesAlmanacScreen
import com.example.ui.theme.SmokeOffTheme
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.MatchViewModel
import com.example.ui.viewmodel.UiState
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

private const val ROUTE_HOME = "home"
private const val ROUTE_PLAYFIELD = "playfield"
private const val ROUTE_DECK_BUILDER = "deck_builder"
private const val ROUTE_PACK_SHOP = "pack_shop"
private const val ROUTE_COLLECTION_BINDER = "collection_binder"
private const val ROUTE_ALMANAC = "almanac"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SmokeOffTheme {
                AppNavigation()
            }
        }
    }
}

@Composable
fun AppNavigation() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        val uid = user.uid
        val displayName = user.displayName ?: "Smoke Champ"
        key(uid) {
            SmokeOffAuthenticatedApp(
                currentUserId = uid,
                initialDisplayName = displayName
            )
        }
    }
}

@Composable
private fun SmokeOffAuthenticatedApp(
    currentUserId: String,
    initialDisplayName: String
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val mainViewModel: MainViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                MainViewModel(
                    repository = SmokeOffRepository(db),
                    onlineRepository = OnlineMatchRepository(db),
                    currentUserId = currentUserId,
                    initialDisplayName = initialDisplayName
                )
            }
        }
    )

    val matchViewModel: MatchViewModel = viewModel(
        key = "match_$currentUserId",
        factory = viewModelFactory {
            initializer { MatchViewModel() }
        }
    )

    val accountRootState by mainViewModel.accountRootState.collectAsStateWithLifecycle()
    val saveSlotsState by mainViewModel.saveSlotsState.collectAsStateWithLifecycle()
    val activeSaveSlotState by mainViewModel.activeSaveSlotState.collectAsStateWithLifecycle()
    val collectionState by mainViewModel.collectionState.collectAsStateWithLifecycle()
    val decksState by mainViewModel.decksState.collectAsStateWithLifecycle()
    val historyState by mainViewModel.matchHistoryState.collectAsStateWithLifecycle()
    val onlineRoomState by mainViewModel.onlineRoomState.collectAsStateWithLifecycle()
    val myActiveOnlineMatches by mainViewModel.myActiveOnlineMatches.collectAsStateWithLifecycle()
    val isOnlineSearching by mainViewModel.isOnlineSearching.collectAsStateWithLifecycle()
    val packSession by mainViewModel.packSession.collectAsStateWithLifecycle()
    val actionMessage by mainViewModel.actionMessage.collectAsStateWithLifecycle()
    val isBusy by mainViewModel.isBusy.collectAsStateWithLifecycle()

    val matchState by matchViewModel.matchState.collectAsStateWithLifecycle()
    val localPlayerSlot by matchViewModel.localPlayerSlot.collectAsStateWithLifecycle()
    val turnSecondsRemaining by matchViewModel.turnSecondsRemaining.collectAsStateWithLifecycle()
    val opponentDisconnectGraceSec by matchViewModel.opponentDisconnectGraceSec.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(actionMessage) {
        val msg = actionMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            mainViewModel.clearMessage()
        }
    }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: ROUTE_HOME

    LaunchedEffect(onlineRoomState?.matchId, onlineRoomState?.status) {
        val room = onlineRoomState
        if (room != null && room.status == "ACTIVE") {
            matchViewModel.attachOnlineSession(
                matchId = room.matchId,
                roomFlow = mainViewModel.onlineRoomState,
                localUid = currentUserId,
                onlineRepository = mainViewModel.onlineRepository
            )
            if (currentRoute != ROUTE_PLAYFIELD) {
                navController.navigate(ROUTE_PLAYFIELD)
            }
        }
    }

    val accountRoot = (accountRootState as? UiState.Success)?.data
    val saveSlots = (saveSlotsState as? UiState.Success)?.data ?: emptyList()
    val activeSlot = (activeSaveSlotState as? UiState.Success)?.data
    val ownedCounts = (collectionState as? UiState.Success)?.data ?: emptyMap()
    val savedDecks = (decksState as? UiState.Success)?.data ?: emptyList()
    val matchHistory = (historyState as? UiState.Success)?.data ?: emptyList()
    val rejoinableMatch = myActiveOnlineMatches.firstOrNull { it.status == "ACTIVE" }

    val errorState = listOf(activeSaveSlotState, collectionState, decksState, historyState)
        .filterIsInstance<UiState.Error>()
        .firstOrNull()

    val isLoungeShell = currentRoute != ROUTE_PLAYFIELD
    val showBottomBar = isLoungeShell &&
        !(activeSaveSlotState is UiState.Loading && errorState == null) &&
        errorState == null &&
        !(currentRoute == ROUTE_PACK_SHOP && packSession != null)

    val navigateTab: (String) -> Unit = { targetRoute ->
        if (targetRoute != currentRoute) {
            navController.navigate(targetRoute) {
                popUpTo(ROUTE_HOME) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (isLoungeShell) {
            BlacklightAmbientBackdrop()
        }

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = if (isLoungeShell) Color.Transparent else MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (showBottomBar) {
                    BlacklightLoungeBottomBar(
                        currentRoute = currentRoute,
                        onSelectRoute = navigateTab
                    )
                }
            }
        ) { innerPadding ->
            if (activeSaveSlotState is UiState.Loading && errorState == null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            } else if (errorState != null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Unable to sync lounge data: ${errorState.message}",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            } else {
                NavHost(
                    navController = navController,
                    startDestination = ROUTE_HOME,
                    enterTransition = { fadeIn(tween(210)) },
                    exitTransition = { fadeOut(tween(160)) },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    composable(ROUTE_HOME) {
                        HomeScreen(
                            accountRoot = accountRoot,
                            activeSlot = activeSlot,
                            saveSlots = saveSlots,
                            savedDecks = savedDecks,
                            ownedTotalUnique = ownedCounts.count { it.value > 0 },
                            onlineRoom = onlineRoomState,
                            rejoinableMatch = rejoinableMatch,
                            isOnlineSearching = isOnlineSearching,
                            isBusy = isBusy,
                            onStartMatch = { mode, p1Deck, p2Deck, firstPlayer, aiDiff ->
                                val p1Name = if (mode == GameMode.AI_BOT) {
                                    accountRoot?.displayName?.take(14) ?: "You"
                                } else {
                                    "Player 1"
                                }
                                val p2Name = if (mode == GameMode.AI_BOT) "${aiDiff.title} AI" else "Player 2"
                                matchViewModel.startMatch(
                                    mode = mode,
                                    player1Name = p1Name,
                                    player1DeckName = p1Deck.name,
                                    player1CardIds = p1Deck.cardIds,
                                    player2Name = p2Name,
                                    player2DeckName = p2Deck.name,
                                    player2CardIds = p2Deck.cardIds,
                                    firstPlayer = firstPlayer,
                                    aiDifficulty = aiDiff
                                )
                                navController.navigate(ROUTE_PLAYFIELD)
                            },
                            onQuickMatch = { deck ->
                                mainViewModel.findOrHostQuickMatch(deck.name, deck.cardIds)
                            },
                            onHostPrivateRoom = { deck, timerSec ->
                                mainViewModel.createPrivateRoom(deck.name, deck.cardIds, timerSec)
                            },
                            onJoinPrivateRoom = { code, deck ->
                                mainViewModel.joinPrivateRoom(code, deck.name, deck.cardIds)
                            },
                            onCancelOnlineLobby = mainViewModel::cancelOnlineMatchLobby,
                            onResumeOnlineMatch = mainViewModel::resumeOnlineRoom,
                            onSwitchSaveSlot = mainViewModel::switchSaveSlot,
                            onCreateSaveSlot = mainViewModel::createSaveSlot,
                            onRenameSaveSlot = mainViewModel::renameSaveSlot,
                            onDeleteSaveSlot = mainViewModel::deleteSaveSlot,
                            onOpenDeckBuilder = { navigateTab(ROUTE_DECK_BUILDER) },
                            onOpenPacks = { navigateTab(ROUTE_PACK_SHOP) },
                            onOpenBinder = { navigateTab(ROUTE_COLLECTION_BINDER) },
                            onOpenAlmanac = { navigateTab(ROUTE_ALMANAC) },
                            onSignOut = {
                                matchViewModel.clearMatch()
                                mainViewModel.clearActiveOnlineRoom()
                                signOut(credentialManager, scope)
                            }
                        )
                    }

                    composable(ROUTE_PLAYFIELD) {
                        val activeMatch = matchState
                        if (activeMatch != null) {
                            PlayfieldScreen(
                                state = activeMatch,
                                localPlayerSlot = if (activeMatch.mode == GameMode.ONLINE_VS) localPlayerSlot else PlayerSlot.PLAYER_1,
                                turnSecondsRemaining = turnSecondsRemaining,
                                opponentDisconnectGraceSec = opponentDisconnectGraceSec,
                                onConfirmPassHandoff = matchViewModel::confirmPassHandoff,
                                onDrawCard = matchViewModel::drawCard,
                                onMulliganHand = matchViewModel::mulliganHand,
                                onPlayStashCard = matchViewModel::playStashCard,
                                onPlaySeshCard = matchViewModel::playSeshCard,
                                onCycleSeshCard = matchViewModel::cycleSeshCard,
                                onPackBowl = matchViewModel::packBowl,
                                onLoadFlowerOntoPaper = matchViewModel::loadFlowerOntoPaper,
                                onLoadBanger = matchViewModel::loadDabIntoBanger,
                                onIgniteTorch = matchViewModel::igniteTorch,
                                onTriggerEmergencySpark = matchViewModel::triggerEmergencySpark,
                                onTakeJointHit = matchViewModel::takeJointHit,
                                onTakeDabHit = matchViewModel::takeDabHit,
                                onEndTurn = matchViewModel::endTurn,
                                onForfeitMatch = matchViewModel::forfeitCurrentMatch,
                                onRecordOutcome = { completed ->
                                    if (matchViewModel.markOutcomeRecorded()) {
                                        val seatSlot = if (completed.mode == GameMode.ONLINE_VS) localPlayerSlot else PlayerSlot.PLAYER_1
                                        val didWin = !completed.isTie && completed.winner == seatSlot
                                        val reward = SmokeOffScoring.computeMatchRewardBreakdown(completed, seatSlot)
                                        val cred = SmokeOffScoring.computeStreetCredBreakdown(completed, seatSlot)
                                        val winnerLabel = when {
                                            completed.isTie -> "Tie"
                                            completed.winner == PlayerSlot.PLAYER_1 -> completed.player1.displayName
                                            else -> completed.player2.displayName
                                        }
                                        val roomMatchId = onlineRoomState?.matchId ?: matchViewModel.onlineRoom.value?.matchId
                                        mainViewModel.recordCompletedMatch(
                                            mode = completed.mode.name,
                                            aiDifficulty = completed.aiDifficulty.name,
                                            player1DeckName = completed.player1.deckName,
                                            player2DeckName = completed.player2.deckName,
                                            player1Score = completed.player1.score,
                                            player2Score = completed.player2.score,
                                            winnerLabel = winnerLabel,
                                            turnsPlayed = completed.turnNumber,
                                            didWin = didWin,
                                            rewardTokens = reward.totalTokens,
                                            streetCredEarned = cred.totalCred,
                                            deterministicMatchDocId = if (completed.mode == GameMode.ONLINE_VS && roomMatchId != null) {
                                                "online_$roomMatchId"
                                            } else null
                                        )
                                    }
                                },
                                onExitMatch = {
                                    matchViewModel.clearMatch()
                                    mainViewModel.clearActiveOnlineRoom()
                                    navController.popBackStack(ROUTE_HOME, inclusive = false)
                                }
                            )
                        } else {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator()
                            }
                        }
                    }

                    composable(ROUTE_DECK_BUILDER) {
                        DeckBuilderScreen(
                            savedDecks = savedDecks,
                            ownedCounts = ownedCounts,
                            isBusy = isBusy,
                            onSaveDeck = mainViewModel::saveDeck,
                            onDeleteDeck = mainViewModel::deleteDeck,
                            onBack = { navigateTab(ROUTE_HOME) }
                        )
                    }

                    composable(ROUTE_PACK_SHOP) {
                        PackOpeningScreen(
                            activeSlot = activeSlot,
                            ownedCounts = ownedCounts,
                            packSession = packSession,
                            isBusy = isBusy,
                            onOpenPack = mainViewModel::openShopPack,
                            onRefreshGlassShop = mainViewModel::manualRefreshGlassShop,
                            onCheckAutoRefresh = { mainViewModel.refreshGlassShopIfExpired(activeSlot) },
                            onBuyGlassPiece = mainViewModel::purchaseGlassShopPiece,
                            onClearReveal = mainViewModel::clearPackSession,
                            onOpenBinder = { navigateTab(ROUTE_COLLECTION_BINDER) },
                            onBack = { navigateTab(ROUTE_HOME) }
                        )
                    }

                    composable(ROUTE_COLLECTION_BINDER) {
                        CollectionBinderScreen(
                            ownedCounts = ownedCounts,
                            onNavigateToShops = { navigateTab(ROUTE_PACK_SHOP) },
                            onBack = { navigateTab(ROUTE_HOME) }
                        )
                    }

                    composable(ROUTE_ALMANAC) {
                        RulesAlmanacScreen(
                            matchHistory = matchHistory,
                            onBack = { navigateTab(ROUTE_HOME) }
                        )
                    }
                }
            }
        }
    }
}
