@file:Suppress("DEPRECATION")

package com.legendAhmed.logiclab.ui.screens

import android.widget.ImageView
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.legendAhmed.logiclab.ui.viewmodel.LoginViewModel
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role as SemanticsRole
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.legendAhmed.logiclab.R
import com.legendAhmed.logiclab.core.localization.AppLanguage
import com.legendAhmed.logiclab.core.localization.LocalAppStrings
import com.legendAhmed.logiclab.core.model.LoginResult
import com.legendAhmed.logiclab.core.model.OrgCreationSummary
import com.legendAhmed.logiclab.core.model.StorageMode
import com.legendAhmed.logiclab.core.model.UserAccount
import com.legendAhmed.logiclab.core.model.UserRole
import com.legendAhmed.logiclab.core.model.formatOrgKeyInput
import com.legendAhmed.logiclab.core.model.generateEnrollKey
import com.legendAhmed.logiclab.core.model.generateOrgKey
import com.legendAhmed.logiclab.core.model.generateOtpCode
import com.legendAhmed.logiclab.core.model.isValidEmail
import com.legendAhmed.logiclab.data.Store
import com.legendAhmed.logiclab.ui.dialogs.CreditsDialog
import com.legendAhmed.logiclab.ui.dialogs.SettingsDialog
import com.legendAhmed.logiclab.ui.dialogs.TermsDialog
import com.legendAhmed.logiclab.ui.theme.AppPalette
import com.legendAhmed.logiclab.ui.theme.Danger
import com.legendAhmed.logiclab.ui.theme.OnlineGreen
import com.legendAhmed.logiclab.ui.theme.Pal
import com.legendAhmed.logiclab.ui.theme.TechMonoFont

@Composable
fun LoginScreen(
    store: Store,
    pal: Pal,
    selectedPalette: AppPalette,
    storageMode: StorageMode,
    externalFolderName: String,
    showGrid: Boolean,
    followSystem: Boolean,
    selectedLanguage: AppLanguage,
    fileSaveAuthorized: Boolean = false,
    hasExternalFolderPerm: Boolean = false,
    notifPermissionGranted: Boolean = true,
    cameraPermissionGranted: Boolean = false,
    micPermissionGranted: Boolean = false,
    onTheme: () -> Unit,
    onToggleGrid: (Boolean) -> Unit,
    onToggleFollowSystem: (Boolean) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onQuickToggleLanguage: () -> Unit,
    onSelectPalette: (AppPalette) -> Unit,
    onSelectStorageMode: (StorageMode) -> Unit,
    onPickExternalFolder: () -> Unit,
    onAuthorizeFileAccess: () -> Unit = {},
    onRevokeFileAccess: () -> Unit = {},
    onRequestNotificationPermission: () -> Unit = {},
    onRequestCameraPermission: () -> Unit = {},
    onRequestMicrophonePermission: () -> Unit = {},
    onBackToSplash: () -> Unit,
    onContinueAsGuest: () -> Unit,
    onAuthenticated: () -> Unit,
    loginViewModel: LoginViewModel = viewModel()
) {
    val s = LocalAppStrings.current
    val ctx = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val vmState by loginViewModel.uiState.collectAsStateWithLifecycle()

    val isRegister = vmState.isRegister
    val identifier = vmState.identifier
    val email = vmState.email
    val password = vmState.password
    val showPass = vmState.showPass
    val selectedRole = vmState.selectedRole
    val loginOrgKey = vmState.loginOrgKey
    val enrollToOrg = vmState.enrollToOrg
    val enrollKey = vmState.enrollKey
    val sentOtp = vmState.sentOtp
    val otpInput = vmState.otpInput
    val emailVerified = vmState.emailVerified
    val orgName = vmState.orgName
    val orgDepartment = vmState.orgDepartment
    val orgContact = vmState.orgContact
    val accountCountText = vmState.accountCountText
    val memberRoles = vmState.memberRoles
    val generatedOrgKey = vmState.generatedOrgKey
    val generatedEnrollKey = vmState.generatedEnrollKey
    val orgProvisionSummary = vmState.orgProvisionSummary
    val agreedToTerms = vmState.agreedToTerms
    val error = vmState.error
    val showSettings = vmState.showSettings
    val showTerms = vmState.showTerms
    val showCredits = vmState.showCredits

    BackHandler { onBackToSplash() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(pal.bg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        val shape = RoundedCornerShape(8.dp)
        val fieldShape = RoundedCornerShape(6.dp)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(pal.card)
                .border(1.dp, pal.border, shape)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onBackToSplash, shape = fieldShape) {
                    Text(s.backToGuide, color = pal.primary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .height(36.dp)
                            .clip(fieldShape)
                            .background(pal.bg)
                            .border(1.dp, pal.border, fieldShape)
                            .clickable(onClick = onQuickToggleLanguage)
                            .padding(horizontal = 10.dp)
                            .testTag("login_lang_toggle_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            s.quickLangBadge,
                            color = pal.primary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Box(
                        Modifier
                            .size(36.dp)
                            .clip(fieldShape)
                            .background(pal.bg)
                            .border(1.dp, pal.border, fieldShape)
                            .clickable(onClick = onTheme),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (pal.dark) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = s.toggleThemeDesc,
                            tint = pal.ink,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Box(
                        Modifier
                            .size(36.dp)
                            .clip(fieldShape)
                            .background(pal.bg)
                            .border(1.dp, pal.border, fieldShape)
                            .clickable { loginViewModel.setShowSettings(true) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = s.settingsDesc,
                            tint = pal.ink,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Box(
                Modifier
                    .size(52.dp)
                    .clip(fieldShape)
                    .background(pal.bg)
                    .border(1.dp, pal.border, fieldShape),
                contentAlignment = Alignment.Center
            ) {
                AndroidView(
                    factory = { context ->
                        ImageView(context).apply {
                            setImageResource(R.mipmap.ic_launcher)
                            scaleType = ImageView.ScaleType.CENTER_CROP
                        }
                    },
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(4.dp))
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(s.appName, color = pal.ink, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text(
                if (isRegister) s.createWorkspaceAccount else s.signInWithUserOrEmail,
                color = pal.sub,
                fontSize = 13.sp
            )

            Spacer(Modifier.height(16.dp))

            // Role Radio Buttons: User vs Organization (shown in BOTH Login and Register)
            Text(
                s.accountRole,
                color = pal.ink,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            val roleOptions = listOf(
                UserRole.USER to s.roleUser,
                UserRole.ORGANIZATION to s.roleOrganization
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                roleOptions.forEach { (role, label) ->
                    val picked = selectedRole == role
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(fieldShape)
                            .background(if (picked) pal.primary.copy(alpha = 0.14f) else pal.bg)
                            .border(1.dp, if (picked) pal.primary else pal.border, fieldShape)
                            .selectable(
                                selected = picked,
                                onClick = { loginViewModel.setSelectedRole(role) },
                                role = SemanticsRole.RadioButton
                            )
                            .padding(horizontal = 8.dp, vertical = 10.dp)
                            .testTag("role_radio_${role.name.lowercase()}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = picked,
                            onClick = null,
                            colors = RadioButtonDefaults.colors(selectedColor = pal.primary, unselectedColor = pal.sub)
                        )
                        Spacer(Modifier.width(4.dp))
                        Column {
                            Text(
                                label,
                                color = if (picked) pal.primary else pal.ink,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                if (role == UserRole.ORGANIZATION) s.roleOrgSub else s.roleUserSub,
                                color = pal.sub,
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Username (or Username/Email on Login)
            OutlinedTextField(
                value = identifier,
                onValueChange = { loginViewModel.setIdentifier(it) },
                label = {
                    Text(
                        when {
                            !isRegister -> s.usernameOrEmail
                            selectedRole == UserRole.ORGANIZATION -> s.ownerUsername
                            else -> s.usernameLabel
                        }
                    )
                },
                singleLine = true,
                shape = fieldShape,
                modifier = Modifier.fillMaxWidth().testTag("username_input")
            )

            // Email + OTP Verification (Register mode)
            if (isRegister) {
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = email,
                        onValueChange = { loginViewModel.setEmail(it) },
                        label = { Text(s.emailAddress) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = pal.primary) },
                        trailingIcon = {
                            if (emailVerified) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = OnlineGreen)
                            }
                        },
                        shape = fieldShape,
                        modifier = Modifier.weight(1f).testTag("register_email_input")
                    )
                    Button(
                        onClick = {
                            if (!isValidEmail(email)) {
                                loginViewModel.setError(s.enterValidEmailFirst)
                            } else {
                                val code = generateOtpCode()
                                loginViewModel.setSentOtp(code)
                                Toast.makeText(ctx, s.otpSentToast(email.trim(), code), Toast.LENGTH_LONG).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = pal.primary),
                        shape = fieldShape,
                        modifier = Modifier.height(52.dp).testTag("send_otp_button")
                    ) {
                        Text(if (sentOtp == null) s.sendOtp else s.resendOtp, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                AnimatedVisibility(visible = sentOtp != null && !emailVerified) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp)
                            .clip(fieldShape)
                            .background(pal.primary.copy(alpha = 0.1f))
                            .border(1.dp, pal.primary, fieldShape)
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            s.testOtpBanner(email.trim(), sentOtp ?: ""),
                            color = pal.primary,
                            fontWeight = FontWeight.Bold,
                            fontFamily = if (s.isArabic) null else TechMonoFont,
                            fontSize = 13.sp,
                            modifier = Modifier.testTag("otp_banner_text")
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = otpInput,
                                onValueChange = { loginViewModel.setOtpInput(it) },
                                label = { Text(s.enterSixDigitOtp) },
                                singleLine = true,
                                shape = fieldShape,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f).testTag("otp_code_input")
                            )
                            Button(
                                onClick = {
                                    if (otpInput == sentOtp) {
                                        loginViewModel.setEmailVerified(true)
                                        Toast.makeText(ctx, s.emailVerifiedToast, Toast.LENGTH_SHORT).show()
                                    } else {
                                        loginViewModel.setError(s.incorrectOtp)
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = pal.primary),
                                shape = fieldShape,
                                modifier = Modifier.height(50.dp).testTag("verify_otp_button")
                            ) {
                                Text(s.verify, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { loginViewModel.setPassword(it) },
                label = { Text(s.passwordLabel) },
                singleLine = true,
                shape = fieldShape,
                visualTransformation = if (showPass) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    TextButton(onClick = { loginViewModel.toggleShowPass() }) {
                        Text(if (showPass) s.hide else s.show, color = pal.primary, fontSize = 12.sp)
                    }
                },
                modifier = Modifier.fillMaxWidth().testTag("password_input")
            )

            // Required Organization Key field when signing in as Organization
            if (!isRegister && selectedRole == UserRole.ORGANIZATION) {
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = loginOrgKey,
                    onValueChange = { loginViewModel.setLoginOrgKey(it) },
                    label = { Text(s.orgKeyLoginLabel) },
                    placeholder = { Text("XXXX-XXXX-XXXX", fontFamily = TechMonoFont) },
                    supportingText = { Text(s.orgKeyLoginHint, color = pal.sub, fontSize = 11.sp) },
                    leadingIcon = { Icon(Icons.Default.Key, contentDescription = null, tint = pal.primary) },
                    singleLine = true,
                    shape = fieldShape,
                    modifier = Modifier.fillMaxWidth().testTag("login_org_key_input")
                )
            }

            // Optional "Enroll to Organization" option during Standard User Registration
            if (isRegister && selectedRole == UserRole.USER) {
                Spacer(Modifier.height(12.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(fieldShape)
                        .background(pal.bg)
                        .border(1.dp, if (enrollToOrg) pal.primary else pal.border, fieldShape)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(fieldShape)
                            .clickable { loginViewModel.setEnrollToOrg(!enrollToOrg) }
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = enrollToOrg,
                            onCheckedChange = { loginViewModel.setEnrollToOrg(it) },
                            colors = CheckboxDefaults.colors(checkedColor = pal.primary, uncheckedColor = pal.sub),
                            modifier = Modifier.testTag("enroll_to_org_checkbox")
                        )
                        Spacer(Modifier.width(4.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                s.enrollToOrgOption,
                                color = if (enrollToOrg) pal.primary else pal.ink,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                s.enrollToOrgDesc,
                                color = pal.sub,
                                fontSize = 11.sp,
                                lineHeight = 14.sp
                            )
                        }
                    }

                    AnimatedVisibility(visible = enrollToOrg) {
                        OutlinedTextField(
                            value = enrollKey,
                            onValueChange = { loginViewModel.setEnrollKey(it) },
                            label = { Text(s.enrollKeyLabel) },
                            placeholder = { Text("XXXX-XXXX", fontFamily = TechMonoFont) },
                            leadingIcon = { Icon(Icons.Default.Key, contentDescription = null, tint = pal.primary) },
                            singleLine = true,
                            shape = fieldShape,
                            modifier = Modifier.fillMaxWidth().testTag("register_enroll_key_input")
                        )
                    }
                }
            }

            // Organization Registration fields (Select Plan & Age removed for standard User registration)
            if (isRegister && selectedRole == UserRole.ORGANIZATION) {
                Spacer(Modifier.height(16.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(fieldShape)
                        .background(pal.bg)
                        .border(1.dp, pal.border, fieldShape)
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Business, contentDescription = null, tint = pal.primary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(s.orgInfoTitle, color = pal.primary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }

                    OutlinedTextField(
                        value = orgName,
                        onValueChange = { loginViewModel.setOrgName(it) },
                        label = { Text(s.orgNameLabel) },
                        singleLine = true,
                        shape = fieldShape,
                        modifier = Modifier.fillMaxWidth().testTag("org_name_input")
                    )
                    OutlinedTextField(
                        value = orgDepartment,
                        onValueChange = { loginViewModel.setOrgDepartment(it) },
                        label = { Text(s.orgDepartmentLabel) },
                        singleLine = true,
                        shape = fieldShape,
                        modifier = Modifier.fillMaxWidth().testTag("org_department_input")
                    )
                    OutlinedTextField(
                        value = orgContact,
                        onValueChange = { loginViewModel.setOrgContact(it) },
                        label = { Text(s.orgContactLabel) },
                        singleLine = true,
                        shape = fieldShape,
                        modifier = Modifier.fillMaxWidth().testTag("org_contact_input")
                    )

                    // Organization Login Key (required at sign-in as Organization)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(fieldShape)
                            .background(pal.card)
                            .border(1.dp, pal.primary, fieldShape)
                            .padding(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Key, contentDescription = null, tint = pal.primary, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(s.orgKeyTestLabel, color = pal.sub, fontSize = 11.sp)
                            }
                            TextButton(onClick = { loginViewModel.regenerateOrgKey() }) {
                                Text(s.newKeyBtn, color = pal.primary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = generatedOrgKey,
                                color = pal.primary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = TechMonoFont,
                                modifier = Modifier.weight(1f).testTag("org_key_text")
                            )
                            IconButton(onClick = {
                                clipboard.setText(AnnotatedString(generatedOrgKey))
                                Toast.makeText(ctx, "${s.copied} $generatedOrgKey", Toast.LENGTH_SHORT).show()
                            }) {
                                Icon(Icons.Default.ContentCopy, contentDescription = s.copy, tint = pal.primary, modifier = Modifier.size(18.dp))
                            }
                        }
                    }

                    // User Enrollment Key (given to user accounts to enroll in this Organization)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(fieldShape)
                            .background(pal.card)
                            .border(1.dp, pal.border, fieldShape)
                            .padding(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Key, contentDescription = null, tint = pal.primary, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(s.enrollKeyGenLabel, color = pal.sub, fontSize = 11.sp)
                            }
                            TextButton(onClick = { loginViewModel.regenerateEnrollKey() }) {
                                Text(s.newKeyBtn, color = pal.primary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = generatedEnrollKey,
                                color = pal.ink,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = TechMonoFont,
                                modifier = Modifier.weight(1f).testTag("org_enroll_key_text")
                            )
                            IconButton(onClick = {
                                clipboard.setText(AnnotatedString(generatedEnrollKey))
                                Toast.makeText(ctx, "${s.copied} $generatedEnrollKey", Toast.LENGTH_SHORT).show()
                            }) {
                                Icon(Icons.Default.ContentCopy, contentDescription = s.copy, tint = pal.primary, modifier = Modifier.size(18.dp))
                            }
                        }
                    }

                    OutlinedTextField(
                        value = accountCountText,
                        onValueChange = { loginViewModel.setAccountCountInput(it) },
                        label = { Text(s.accountCountLabel) },
                        singleLine = true,
                        shape = fieldShape,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth().testTag("org_account_count_input")
                    )

                    Text(
                        s.assignRolesHeader(memberRoles.size),
                        color = pal.ink,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    memberRoles.forEachIndexed { idx, roleVal ->
                        OutlinedTextField(
                            value = roleVal,
                            onValueChange = { loginViewModel.updateMemberRole(idx, it) },
                            label = { Text(s.empRoleLabel(idx + 1)) },
                            singleLine = true,
                            shape = fieldShape,
                            modifier = Modifier.fillMaxWidth().testTag("org_role_input_$idx")
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(fieldShape)
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = agreedToTerms,
                    onCheckedChange = { loginViewModel.setAgreedToTerms(it) },
                    colors = CheckboxDefaults.colors(checkedColor = pal.primary, uncheckedColor = pal.sub)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    s.agreePrefix,
                    color = pal.sub,
                    fontSize = 12.sp,
                    modifier = Modifier.clickable { loginViewModel.setAgreedToTerms(!agreedToTerms) }
                )
                Text(
                    s.termsAndConditions,
                    color = pal.primary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    textDecoration = TextDecoration.Underline,
                    modifier = Modifier.clickable { loginViewModel.setShowTerms(true) }
                )
            }

            if (error != null) {
                Spacer(Modifier.height(6.dp))
                Text(error!!, color = Danger, fontSize = 12.sp, modifier = Modifier.fillMaxWidth())
            }

            Spacer(Modifier.height(14.dp))

            Button(
                onClick = {
                    if (!agreedToTerms) {
                        loginViewModel.setError(s.agreeTermsError)
                        return@Button
                    }
                    if (isRegister) {
                        if (!emailVerified) {
                            loginViewModel.setError(s.verifyOtpFirstError)
                            return@Button
                        }
                        if (selectedRole == UserRole.USER) {
                            val (ok, err) = store.registerUser(
                                username = identifier,
                                email = email,
                                password = password,
                                enrollToOrg = enrollToOrg,
                                enrollKey = enrollKey,
                                ar = s.isArabic
                            )
                            if (ok) {
                                store.login(identifier, password, UserRole.USER, ar = s.isArabic)
                                onAuthenticated()
                            } else {
                                loginViewModel.setError(err)
                            }
                        } else {
                            val count = accountCountText.toIntOrNull()?.coerceIn(1, 20)
                            if (count == null) {
                                loginViewModel.setError(s.invalidAccountCountError)
                                return@Button
                            }
                            val finalRoles = loginViewModel.syncMemberRolesCount(count)
                            val (createdMembers, err) = store.registerOrganization(
                                ownerUsername = identifier,
                                ownerEmail = email,
                                ownerPassword = password,
                                orgName = orgName,
                                orgDepartment = orgDepartment,
                                orgContact = orgContact,
                                memberRoles = finalRoles,
                                orgKey = generatedOrgKey,
                                enrollKey = generatedEnrollKey,
                                ar = s.isArabic
                            )
                            if (createdMembers != null) {
                                store.login(
                                    identifier = identifier,
                                    password = password,
                                    selectedRole = UserRole.ORGANIZATION,
                                    orgKey = generatedOrgKey,
                                    ar = s.isArabic
                                )
                                loginViewModel.setOrgProvisionSummary(
                                    OrgCreationSummary(
                                        orgKey = generatedOrgKey,
                                        enrollKey = generatedEnrollKey,
                                        members = createdMembers
                                    )
                                )
                            } else {
                                loginViewModel.setError(err)
                            }
                        }
                    } else {
                        when (val res = store.login(identifier, password, selectedRole, orgKey = loginOrgKey, ar = s.isArabic)) {
                            is LoginResult.Success -> onAuthenticated()
                            is LoginResult.Error -> loginViewModel.setError(res.message)
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = pal.primary),
                shape = fieldShape,
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("login_submit_button")
            ) {
                Text(
                    when {
                        isRegister && selectedRole == UserRole.ORGANIZATION -> s.createOrgAccount
                        isRegister -> s.createUserAccount
                        selectedRole == UserRole.ORGANIZATION -> s.loginAsOrg
                        else -> s.loginAsUser
                    },
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }

            Spacer(Modifier.height(10.dp))

            OutlinedButton(
                onClick = onContinueAsGuest,
                border = BorderStroke(1.dp, pal.border),
                shape = fieldShape,
                colors = ButtonDefaults.outlinedButtonColors(containerColor = pal.bg),
                modifier = Modifier.fillMaxWidth().height(46.dp).testTag("continue_guest_button")
            ) {
                Text(
                    s.continueAsGuest,
                    color = pal.ink,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
            }

            Spacer(Modifier.height(6.dp))

            TextButton(onClick = { loginViewModel.toggleRegisterMode() }) {
                Text(
                    if (isRegister) s.alreadyHaveAccount else s.newHereCreateAccount,
                    color = pal.primary,
                    fontSize = 13.sp
                )
            }

            Text(
                text = s.developerCredits,
                color = pal.primary,
                fontSize = 12.sp,
                textDecoration = TextDecoration.Underline,
                modifier = Modifier
                    .clickable { loginViewModel.setShowCredits(true) }
                    .padding(4.dp)
            )
        }
    }

    orgProvisionSummary?.let { summary ->
        AlertDialog(
            onDismissRequest = {
                loginViewModel.setOrgProvisionSummary(null)
                onAuthenticated()
            },
            containerColor = pal.card,
            shape = RoundedCornerShape(8.dp),
            title = { Text(s.orgCreatedTitle, color = pal.ink, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(s.orgCreatedKeyLabel, color = pal.sub, fontSize = 12.sp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .background(pal.bg)
                            .border(1.dp, pal.primary, RoundedCornerShape(6.dp))
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            summary.orgKey,
                            color = pal.primary,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = TechMonoFont,
                            fontSize = 15.sp,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = {
                            clipboard.setText(AnnotatedString(summary.orgKey))
                            Toast.makeText(ctx, "${s.copied} ${summary.orgKey}", Toast.LENGTH_SHORT).show()
                        }) {
                            Icon(Icons.Default.ContentCopy, contentDescription = s.copy, tint = pal.primary, modifier = Modifier.size(18.dp))
                        }
                    }

                    Text(s.orgCreatedEnrollKeyLabel, color = pal.sub, fontSize = 12.sp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .background(pal.bg)
                            .border(1.dp, pal.border, RoundedCornerShape(6.dp))
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            summary.enrollKey,
                            color = pal.ink,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = TechMonoFont,
                            fontSize = 15.sp,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = {
                            clipboard.setText(AnnotatedString(summary.enrollKey))
                            Toast.makeText(ctx, "${s.copied} ${summary.enrollKey}", Toast.LENGTH_SHORT).show()
                        }) {
                            Icon(Icons.Default.ContentCopy, contentDescription = s.copy, tint = pal.primary, modifier = Modifier.size(18.dp))
                        }
                    }

                    Text(s.provisionedEmployeesLabel, color = pal.ink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    LazyColumn(modifier = Modifier.heightIn(max = 160.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(summary.members, key = { it.username }) { m ->
                            Text(
                                "${m.username} (${m.customRoleTitle}) | ${m.tempPassword}",
                                color = pal.sub,
                                fontSize = 12.sp,
                                fontFamily = TechMonoFont
                            )
                        }
                    }
                    Text(s.orgProvisionHint, color = pal.sub, fontSize = 11.sp)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    loginViewModel.setOrgProvisionSummary(null)
                    onAuthenticated()
                }) {
                    Text(s.continueBtn, color = pal.primary, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    if (showSettings) {
        SettingsDialog(
            username = "Guest",
            userRole = UserRole.USER,
            isLoggedIn = false,
            dark = pal.dark,
            showGrid = showGrid,
            followSystem = followSystem,
            selectedLanguage = selectedLanguage,
            selectedPalette = selectedPalette,
            storageMode = storageMode,
            externalFolderName = externalFolderName,
            fileSaveAuthorized = fileSaveAuthorized,
            hasExternalFolderPerm = hasExternalFolderPerm,
            notifPermissionGranted = notifPermissionGranted,
            cameraPermissionGranted = cameraPermissionGranted,
            micPermissionGranted = micPermissionGranted,
            pal = pal,
            onToggleDark = { onTheme() },
            onToggleGrid = onToggleGrid,
            onToggleFollowSystem = onToggleFollowSystem,
            onSelectLanguage = onSelectLanguage,
            onSelectPalette = onSelectPalette,
            onSelectStorageMode = onSelectStorageMode,
            onPickExternalFolder = onPickExternalFolder,
            onAuthorizeFileAccess = onAuthorizeFileAccess,
            onRevokeFileAccess = onRevokeFileAccess,
            onRequestNotificationPermission = onRequestNotificationPermission,
            onRequestCameraPermission = onRequestCameraPermission,
            onRequestMicrophonePermission = onRequestMicrophonePermission,
            onOpenOrganizationPanel = {},
            onSwitchUser = {},
            onSignIn = { loginViewModel.setShowSettings(false) },
            onOpenTerms = { loginViewModel.setShowTerms(true) },
            onOpenCredits = { loginViewModel.setShowCredits(true) },
            onLogout = { loginViewModel.setShowSettings(false) },
            onClose = { loginViewModel.setShowSettings(false) }
        )
    }

    if (showTerms) TermsDialog(pal) { loginViewModel.setShowTerms(false) }
    if (showCredits) CreditsDialog(pal) { loginViewModel.setShowCredits(false) }
}
