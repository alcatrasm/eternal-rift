package com.example.game
import android.content.SharedPreferences
import androidx.compose.runtime.*
import kotlin.math.*
class RiftGame(private val prefs: SharedPreferences) {
 val worlds=listOf("Verdant Wilds","Ember Foundry","Frozen Hollow","Crystal Caverns","Shadow Marsh","Astral Peaks","Sunken Ruins","Storm Citadel","Obsidian Wastes","Lunar Garden","Void Nexus","Eternal Rift")
 val enemies=listOf("Slime","Wolf","Wraith","Golem","Knight")
 var gold by mutableStateOf(prefs.getFloat("gold",0f).toDouble())
 var essence by mutableStateOf(prefs.getInt("essence",0))
 var world by mutableStateOf(prefs.getInt("world",0).coerceIn(0,11))
 var wave by mutableStateOf(prefs.getInt("wave",0).coerceIn(0,5))
 var level by mutableStateOf(prefs.getInt("level",1))
 var village by mutableStateOf(prefs.getInt("village",0))
 var gear by mutableStateOf(prefs.getInt("gear",0))
 var companion by mutableStateOf(prefs.getInt("companion",0))
 var skill by mutableStateOf(prefs.getInt("skill",0))
 var kills by mutableStateOf(prefs.getInt("kills",0))
 var prestige by mutableStateOf(prefs.getInt("prestige",0))
 var turkish by mutableStateOf(prefs.getBoolean("tr",true))
 var hp by mutableStateOf(maxHp())
 var offline by mutableStateOf(0.0)
 val power get()=(level*5.0+gear*8+skill*4+companion*3)*(1+prestige*0.5)
 val cost get()=20.0*1.18.pow(level-1)
 init { val seconds=((System.currentTimeMillis()-prefs.getLong("time",System.currentTimeMillis()))/1000).coerceIn(0,86400); offline=seconds*(village+companion)*0.5; gold+=offline }
 fun maxHp()=30.0*2.0.pow(world)* (if(wave==5) 8 else wave+1)
 fun attack(mult:Double=1.0){ hp-=power*mult; if(hp<=0){gold+=maxHp()/3; kills++; if(wave==5){essence+=world+1;world=(world+1).coerceAtMost(11);wave=0}else wave++;hp=maxHp()} }
 fun tick(){attack(0.3);gold+=village*0.5}
 fun buy(kind:Int){val n=when(kind){0->level;1->gear+1;2->village+1;3->companion+1;else->skill+1};val price=20.0*1.18.pow(n-1)*(kind+1);if(gold<price)return;gold-=price;when(kind){0->level++;1->gear++;2->village++;3->companion++;else->skill++};save()}
 fun ascend(){if(essence<10)return;essence-=10;prestige++;world=0;wave=0;level=1;gold=0.0;hp=maxHp();save()}
 fun save(){prefs.edit().putFloat("gold",gold.coerceAtMost(Float.MAX_VALUE.toDouble()).toFloat()).putInt("essence",essence).putInt("world",world).putInt("wave",wave).putInt("level",level).putInt("village",village).putInt("gear",gear).putInt("companion",companion).putInt("skill",skill).putInt("kills",kills).putInt("prestige",prestige).putBoolean("tr",turkish).putLong("time",System.currentTimeMillis()).apply()}
}