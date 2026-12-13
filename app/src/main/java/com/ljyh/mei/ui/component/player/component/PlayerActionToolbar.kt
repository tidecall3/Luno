                AirPlayOutputButton()
                }

                PlayerAction.QUEUE -> {
                    PlayerPageActionButton(
                        systemName = action.systemName,
                        contentDescription = stringResource(action.labelRes),
                        isSelected = queueVisible,
                        iconSize = 24.dp,
                        iconWeight = FontWeight.SemiBold,
                        pressedAlpha = pressedAlpha,
                        onClick = onPlaylistClick
                    )
                }

                PlayerAction.LYRICS -> {
                    PlayerPageActionButton(
                        systemName = if (lyricsVisible) "quote.bubble.fill" else action.systemName,
                        contentDescription = stringResource(action.labelRes),
                        isSelected = lyricsVisible,
                        pressedAlpha = pressedAlpha,
                        onClick = onLyricClick
                    )
                }

                PlayerAction.SLEEP_TIMER -> {
                    Box(
                        modifier = Modifier.size(42.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        AnimatedContent(
                            targetState = sleepTimerEnabled,
                            label = "sleepTimer"
                        ) { isEnabled ->
                            if (isEnabled) {
                                Box(
                                    modifier = Modifier
                                        .clip(ContinuousRoundedRectangle(50))
                                        .background(Color.White.copy(alpha = 0.2f))
                                        .clickable(
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = null,
                                            onClick = onSleepTimerClick,
                                        )
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = if (sleepTimer.state == SleepTimerState.EndOfTrack) {
                                            stringResource(com.ljyh.mei.R.string.sleep_timer_track_short)
                                        } else {
                                            makeTimeString(((sleepTimer.remainingMillis + 999L) / 1_000L) * 1_000L)
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                }
                            } else {
                                // 普通图标状态
                                ShadowedIconButton(
                                    pressedAlpha = pressedAlpha,
                                    onClick = onSleepTimerClick
                                ) {
                                    SfIcon(
                                        action.systemName,
                                        stringResource(action.labelRes),
                                        tint = Color.White,
                                        size = 24.dp,
                                        weight = FontWeight.SemiBold,
                                    )
                                }
                            }
                        }
                    }
                }

                PlayerAction.ADD_TO_PLAYLIST -> {
                    ShadowedIconButton(
                        pressedAlpha = pressedAlpha,
                        onClick = onAddToPlaylistClick
                    ) {
                        SfIcon(
                            action.systemName,
                            stringResource(action.labelRes),
                            tint = Color.White,
                            size = 24.dp,
                            weight = FontWeight.SemiBold,
                        )
                    }
                }

                PlayerAction.DOWNLOAD -> {
                    ShadowedIconButton(
                        pressedAlpha = pressedAlpha,
                        onClick = onDownloadClick,
                    ) {
                        SfIcon(
                            action.systemName,
                            stringResource(action.labelRes),
                            tint = Color.White,
                            weight = FontWeight.SemiBold,
                        )
                    }
                }

                PlayerAction.MORE -> {
                    ShadowedIconButton(
                        pressedAlpha = pressedAlpha,
                        onClick = onMoreClick
                    ) {
                        SfIcon(
                            action.systemName,
                            stringResource(action.labelRes),
                            tint = Color.White,
                            size = 24.dp,
                            weight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        }

    }
}

@Composable
internal fun PlayerPlayModeButton(
    playMode: PlayMode,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    pressedAlpha: Float = 0.3f,
) {
    ShadowedIconButton(
        modifier = modifier,
        pressedAlpha = pressedAlpha,
        onClick = onClick,
    ) {
        val systemName = when (playMode) {
            PlayMode.REPEAT_MODE_ONE -> "repeat.1"
            PlayMode.REPEAT_MODE_ALL -> "repeat"
            PlayMode.SHUFFLE_MODE_ALL -> "shuffle"
        }
        AnimatedContent(targetState = systemName, label = "PlayModeIcon") { target ->
            SfIcon(
                target,
                stringResource(com.ljyh.mei.R.string.player_action_play_mode),
                tint = Color.White,
                weight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
internal fun PlayerPageActionButton(
    systemName: String,
    contentDescription: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    iconSize: Dp = 24.dp,
    iconWeight: FontWeight = FontWeight.SemiBold,
    pressedAlpha: Float = 0.3f,
    enabled: Boolean = true,
    showSelectedBackground: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val selectedBackground = isSelected && showSelectedBackground
    ShadowedIconButton(
        modifier = modifier.semantics { selected = isSelected },
        onClick = onClick,
        enabled = enabled,
        pressedAlpha = pressedAlpha,
        dimOnPress = !selectedBackground,
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .then(
                    if (selectedBackground) Modifier.graphicsLayer {
                        // Keep the glyph cutout inside the button background.
                        compositingStrategy = CompositingStrategy.Offscreen
                    } else Modifier
                )
                .background(if (selectedBackground) Color.White else Color.Transparent, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            SfIcon(
                systemName = systemName,
                contentDescription = contentDescription,
                modifier = if (selectedBackground) Modifier.graphicsLayer {
                    blendMode = BlendMode.DstOut
                    compositingStrategy = CompositingStrategy.Offscreen
                } else Modifier,
                tint = Color.White,
                size = iconSize,
                weight = iconWeight,
            )
        }
    }
}

@Composable
fun ShadowedIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    pressedAlpha: Float = 0.3f,
    dimOnPress: Boolean = true,
    content: @Composable () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    Box(
        modifier = modifier
            .size(42.dp)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier.graphicsLayer {
                alpha = if (isPressed && dimOnPress) pressedAlpha else 1f
            }
        ) {
            content()
        }
    }
}
