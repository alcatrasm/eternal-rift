package com.example.ui.screens
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.dp
import com.example.game.RiftGame
import kotlinx.coroutines.delay
@Composable fun RiftScreen(g:RiftGame){
 var tab by remember { mutableIntStateOf(0) }
 var jump by remember { mutableStateOf(false) }
 var mini by remember { mutableIntStateOf(0) }
 fun tr(a:String,b:String)=if(g.turkish)a else b
 LaunchedEffect(g){while(true){delay(1000);g.tick();g.save()}}
 LaunchedEffect(jump){if(jump){delay(350);jump=false}}
 Column(Modifier.fillMaxSize().safeDrawingPadding().padding(12.dp).verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(10.dp)){
 Text("ETERNAL RIFT",style=MaterialTheme.typography.headlineLarge)
 Row(horizontalArrangement=Arrangement.spacedBy(12.dp)){Text("Gold: "+g.gold.toLong());Text("Rift: "+g.essence);Text("Lv. "+g.level)}
 if(g.offline>0) Text(tr("Çevrim dışı kazanç: ","Offline reward: ")+g.offline.toLong())
 Row { listOf(tr("Savaş","Battle"),tr("Gelişim","Upgrade"),tr("Köy","Village"),tr("Diğer","More")).forEachIndexed { i,s -> TextButton(onClick={tab=i}){Text(s)} } }
 when(tab){
 0->{
 Text(g.worlds[g.world]+" • "+(if(g.wave==5)"BOSS" else g.enemies[g.wave]))
 Canvas(Modifier.fillMaxWidth().height(220.dp)){
 val w=size.width;val h=size.height;val p=w/48
 drawRect(Color(0xFF15152F))
 for(i in 0..25){drawRect(Color(0xFF38345A),Offset(i*w/25,h*(0.18f+(i%5)*0.09f)),Size(w/25,h))}
 drawRect(Color(0xFF353D43),Offset(0f,h*0.82f),Size(w,h*0.18f))
 val y=h*(if(jump)0.36f else 0.59f)
 drawRect(Color(0xFF69CFE8),Offset(w*.22f,y),Size(p*4,p*6))
 drawRect(Color(0xFFE8D6AC),Offset(w*.22f+p,y-p*2),Size(p*2,p*2))
 drawRect(Color(0xFFFFD36B),Offset(w*.22f+p*4,y+p),Size(p*4,p))
 val e=if(g.wave==5)8 else 5
 drawRect(Color(0xFFBA536E),Offset(w*.70f,h*.82f-p*e),Size(p*e,p*e))
 drawRect(Color.Yellow,Offset(w*.70f+p,h*.82f-p*(e-1)),Size(p,p))
 }
 LinearProgressIndicator(progress={ (g.hp/g.maxHp()).toFloat().coerceIn(0f,1f)},modifier=Modifier.fillMaxWidth())
 Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){Button(onClick={g.attack()}){Text(tr("Saldır","Attack"))};Button(onClick={jump=true;g.attack(0.5)}){Text(tr("Zıpla","Jump"))};Button(onClick={g.attack(2.0)}){Text("Nova")}}
 }
 1->{listOf(tr("Güç","Power"),tr("Ekipman","Gear"),tr("Yetenek","Skill")).zip(listOf(0,1,4)).forEach{(s,i)->Button(onClick={g.buy(i)},modifier=Modifier.fillMaxWidth()){Text(s+" +")}};Text("DMG: "+g.power.toLong());Text("Gear: "+g.gear+" • Skill: "+g.skill)}
 2->{Text(tr("Köy seviyesi","Village level")+": "+g.village);Button(onClick={g.buy(2)}){Text(tr("Köyü geliştir","Upgrade village"))};Text(tr("Yoldaş","Companion")+": "+g.companion);Button(onClick={g.buy(3)}){Text(tr("Yoldaş geliştir","Upgrade companion"))}}
 else->{Text("Kills: "+g.kills+" • Prestige: "+g.prestige);Button(onClick={g.ascend()}){Text("Ascension (10 Rift)")};Button(onClick={g.turkish=!g.turkish;g.save()}){Text("TR / EN")};Text("Energy Harvest: "+mini);Button(onClick={mini++;if(mini%10==0){g.gold+=25;g.save()}}){Text(tr("Kristal topla","Harvest crystal"))};Button(onClick={g.save()}){Text(tr("Kaydet","Save"))}}
 }
 }
}