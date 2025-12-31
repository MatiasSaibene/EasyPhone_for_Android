@file:OptIn(ExperimentalFoundationApi::class)

package org.matiassaibene.easyphone

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Bundle
import android.provider.ContactsContract
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import org.matiassaibene.easyphone.ui.theme.EasyPhoneTheme
import org.matiassaibene.easyphone.ui.theme.MichromaFont


sealed class Screen(val route: String){
    object Dialer: Screen("dialer")
    object Contacts: Screen("contacts")
}

data class Contact(val name: String, val number: String)


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EasyPhoneTheme{
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    AppNavigation()
                }
            }
        }
    }
}

@Composable
fun AppNavigation(){
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Screen.Dialer.route){
        composable(Screen.Dialer.route){
            DialScreen(onNavigateToContacts = {
                navController.navigate(Screen.Contacts.route)
            })
        }

        composable(Screen.Contacts.route){
            ContactsScreen(onBack = {
                navController.popBackStack()
            })
        }
    }
}

@Composable
fun ContactsScreen(onBack: () -> Unit){
    val context = LocalContext.current
    var contactList by remember {mutableStateOf(emptyList<Contact>())}
    var permissionGranted by remember {mutableStateOf(false)}

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        isGranted ->
            permissionGranted = isGranted

        if (isGranted){
            contactList = fetchContacts(context)
        }
    }

    LaunchedEffect(Unit){
        launcher.launch(Manifest.permission.READ_CONTACTS)
    }

    Column(modifier = Modifier
        .safeDrawingPadding()
        .fillMaxSize()
        .background(MaterialTheme.colorScheme.background)) {

        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(8.dp)) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back_txt))
            }
            Text(stringResource(R.string.contacts_list_txt), style = MaterialTheme.typography.bodyLarge)
        }

        if (permissionGranted) {
            LazyColumn {
                items(contactList) { contact ->
                    ListItem(
                        headlineContent = { Text(contact.name, style = MaterialTheme.typography.headlineMedium) },
                        supportingContent = { Text(contact.number) },
                        leadingContent = {
                            Icon(Icons.Default.AccountCircle, contentDescription = null, modifier = Modifier.size(40.dp))
                        },
                        trailingContent = {
                            MakeCallButton(modifier = Modifier.size(75.dp),
                            onClick = {makeCall(context, contact.number)})
                        }
                    )
                }
            }
            HorizontalDivider(thickness = 0.5.dp, color = Color.LightGray)
        } else {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(stringResource(R.string.permissions_needed_to_display_contacts_txt))
            }
        }
    }
}

@Composable
fun DialScreen(onNavigateToContacts: () -> Unit) {
    var myDialedNumber by remember {mutableStateOf("")}
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        isGranted -> if(isGranted){
            val intent = Intent(Intent.ACTION_CALL).apply {data = "tel:$myDialedNumber".toUri() }
            context.startActivity(intent)
        } else {
            Toast.makeText(context,
                context.getString(R.string.permission_to_call_denied_txt), Toast.LENGTH_SHORT).show()
        }
    }

    val haptic = LocalHapticFeedback.current

    val toneGenerator = remember{ ToneGenerator(AudioManager.STREAM_DTMF, 100) }

    //Keyboard
    Column (modifier = Modifier
        .safeDrawingPadding()
        .fillMaxSize()){
        //Visor (TextField)
        Box(modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            TextField(
                value = myDialedNumber,
                onValueChange = {},
                readOnly = true, //Avoid use system keyboard
                placeholder = {Text(stringResource(R.string.dial_number_txt), style = MaterialTheme.typography.headlineMedium)},
                textStyle = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.fillMaxWidth(),
                colors = TextFieldDefaults.colors(
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                )
            )
        }
        Keypad(onKeyPress = { digit ->
            if (myDialedNumber.length < 15) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)

                val tone = when (digit) {
                    "1" -> ToneGenerator.TONE_DTMF_1
                    "2" -> ToneGenerator.TONE_DTMF_2
                    "3" -> ToneGenerator.TONE_DTMF_3
                    "4" -> ToneGenerator.TONE_DTMF_4
                    "5" -> ToneGenerator.TONE_DTMF_5
                    "6" -> ToneGenerator.TONE_DTMF_6
                    "7" -> ToneGenerator.TONE_DTMF_7
                    "8" -> ToneGenerator.TONE_DTMF_8
                    "9" -> ToneGenerator.TONE_DTMF_9
                    "0", "+" -> ToneGenerator.TONE_DTMF_0
                    "*" -> ToneGenerator.TONE_DTMF_S
                    "#" -> ToneGenerator.TONE_DTMF_P
                    else -> -1
                }

                if (tone != -1) {
                    toneGenerator.startTone(tone, 150)
                }

                myDialedNumber += digit
            }
        })
        Spacer(modifier = Modifier.weight(1f))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 5.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            PhonebookIcon(
                modifier = Modifier.size(100.dp),
                          onClick = onNavigateToContacts
            )

            MakeCallButton(modifier = Modifier.size(150.dp)){
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                if(myDialedNumber.isNotEmpty()){
                    val permissionCheck = ContextCompat.checkSelfPermission(context, Manifest.permission.CALL_PHONE)

                    if(permissionCheck == PackageManager.PERMISSION_GRANTED){
                        val intent = Intent(Intent.ACTION_CALL).apply {
                            data = "tel:$myDialedNumber".toUri()
                        }
                        context.startActivity(intent)
                    } else {
                        launcher.launch(Manifest.permission.CALL_PHONE)
                    }
                }
            }

            DeleteNumberButton(modifier = Modifier.size(100.dp)) {
                if (myDialedNumber.isNotEmpty()) {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    myDialedNumber = myDialedNumber.dropLast(1)
                }
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            toneGenerator.release()
        }
    }

}

@Composable
fun Keypad(onKeyPress: (String) -> Unit){
    Column {
        Row {
            PhoneKey("1", Modifier.weight(1f), onClick = onKeyPress)
            PhoneKey("2", Modifier.weight(1f), onClick = onKeyPress)
            PhoneKey("3", Modifier.weight(1f), onClick = onKeyPress)
        }
        Row {
            PhoneKey("4", Modifier.weight(1f), onClick = onKeyPress)
            PhoneKey("5", Modifier.weight(1f), onClick = onKeyPress)
            PhoneKey("6", Modifier.weight(1f), onClick = onKeyPress)
        }
        Row {
            PhoneKey("7", Modifier.weight(1f), onClick = onKeyPress)
            PhoneKey("8", Modifier.weight(1f), onClick = onKeyPress)
            PhoneKey("9", Modifier.weight(1f), onClick = onKeyPress)
        }
        Row {
            PhoneKey("*", Modifier.weight(1f), onClick = onKeyPress)
            PhoneKey("0", Modifier.weight(1f), onClick = onKeyPress, onLongClick = { onKeyPress("+") })
            PhoneKey("#", Modifier.weight(1f), onClick = onKeyPress)
        }
    }
}

@Composable
fun PhoneKey(
    whichKey: String,
    modifier: Modifier,
    onClick: (String) -> Unit,
    onLongClick: ((String) -> Unit)? = null
) {

    val additionalText: String

    when (whichKey) {
        "2" -> {
            additionalText = "A B C"
        }
        "3" -> {
            additionalText = "D E F"
        }
        "4" -> {
            additionalText = "G H I"
        }
        "5" -> {
            additionalText = "J K L"
        }
        "6" -> {
            additionalText = "M N O"
        }
        "7" -> {
            additionalText = "P Q R S"
        }
        "8" -> {
            additionalText = "T U V"
        }
        "9" -> {
            additionalText = "W X Y Z"
        }
        "0" -> {
            additionalText = "+"
        }
        else -> {
            additionalText = ""
        }
    }

    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RectangleShape,
        modifier = modifier
            .aspectRatio(1f)
            .combinedClickable(
                onClick = { onClick(whichKey) },
                onLongClick = {
                    onLongClick?.invoke(whichKey)
                })
    ) {
        Box(contentAlignment = Alignment.Center) {
            Column (verticalArrangement = Arrangement.SpaceEvenly, horizontalAlignment = Alignment.CenterHorizontally){
                Text(
                    text = whichKey,
                    fontFamily = MichromaFont,
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = additionalText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            }
        }

}


@Composable
fun DeleteNumberButton(modifier: Modifier, onClick: () -> Unit) {
    val deleteNumberRedIcon = painterResource(R.drawable.deletenumber_icon)

    Image(
        painter = deleteNumberRedIcon,
        contentDescription = stringResource(R.string.delete_last_written_number_or_character_txt),
        modifier = modifier.clickable{onClick()},
        contentScale = ContentScale.Fit
    )

}

@Composable
fun MakeCallButton(modifier: Modifier = Modifier, onClick: () -> Unit){
    val callButtonGreenIcon = painterResource(R.drawable.makecall_button_green_icon)

    Image(
        painter = callButtonGreenIcon,
        contentDescription = stringResource(R.string.make_the_call_txt),
        modifier = modifier.clickable{onClick()},
        contentScale = ContentScale.Fit
    )
}

@Composable
fun PhonebookIcon(modifier: Modifier = Modifier, onClick: () -> Unit){
    val phonebookBlackIcon = painterResource(R.drawable.phonebook_icon)

    Image(
        painter = phonebookBlackIcon,
        contentDescription = stringResource(R.string.open_phonebook_txt),
        modifier = modifier.clickable{onClick()},
        contentScale = ContentScale.Fit
    )
}

fun fetchContacts(context: Context): List<Contact>{

    val contactsList = mutableListOf<Contact>()
    val cursor = context.contentResolver.query(
        ContactsContract.CommonDataKinds.Phone.CONTENT_URI, null, null, null, ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME + " ASC"
    )

    cursor?.use {
        val nameIndex = it.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
        val numberIndex = it.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)

        while(it.moveToNext()){
            val name = it.getString(nameIndex)
            val number = it.getString(numberIndex)

            contactsList.add(Contact(name, number))
        }
    }

    return contactsList
}

fun makeCall(context: Context, number: String) {

    val hasPermission = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.CALL_PHONE
    ) == PackageManager.PERMISSION_GRANTED

    if (hasPermission) {
        try {
            val intent = Intent(Intent.ACTION_CALL).apply {
                data = "tel:$number".toUri()
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    } else {
        val intent = Intent(Intent.ACTION_DIAL).apply {
            data = "tel:$number".toUri()
        }
        context.startActivity(intent)
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewMainActivity(){
    EasyPhoneTheme{
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            AppNavigation()
        }
    }
}
