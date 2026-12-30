package com.example.ui.screens
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.catalog.TeamCatalog
import com.example.data.model.PlayerCareerState
import com.example.ui.components.BroadcastTopBar
import com.example.ui.components.FcPrimaryButton
import com.example.ui.components.TeamCrest
import com.example.ui.theme.*

@Composable
fun PlayerCareerScreen(career: PlayerCareerState?, onBack: () -> Unit, onCreate: (String,String,String,String) -> Unit, onPlayMatch: () -> Unit, onTrain: () -> Unit, onTransfer: (String) -> Unit) {
 var name by remember { mutableStateOf("") }; var nation by remember { mutableStateOf("Germany") }
 var position by remember { mutableStateOf("FWD") }; var clubId by remember { mutableStateOf("real_madrid") }
 val club = TeamCatalog.getById(career?.clubId ?: clubId)
 Column(Modifier.fillMaxSize().background(PitchVoid).windowInsetsPadding(WindowInsets.safeDrawing)) {
  BroadcastTopBar(title="PLAYER CAREER", subtitle="Your journey. Your shirt. Your legacy.", onBack=onBack, trailing={ if(career==null) FcPrimaryButton("CREATE PLAYER",{onCreate(name,nation,position,clubId)},icon=Icons.Filled.PlayArrow) })
  if(career==null) {
   Row(Modifier.fillMaxSize().padding(16.dp),horizontalArrangement=Arrangement.spacedBy(14.dp)) {
    Column(Modifier.weight(.42f).fillMaxHeight().clip(RoundedCornerShape(14.dp)).background(StadiumCard).padding(14.dp),verticalArrangement=Arrangement.spacedBy(10.dp)) {
     Text("PLAYER PROFILE",fontFamily=DisplayFontFamily,fontSize=20.sp,fontWeight=FontWeight.Black,color=PitchVolt)
     OutlinedTextField(name,{name=it},label={Text("Player name")},singleLine=true,modifier=Modifier.fillMaxWidth())
     OutlinedTextField(nation,{nation=it},label={Text("Nationality")},singleLine=true,modifier=Modifier.fillMaxWidth())
     Text("POSITION",color=BroadcastMuted,fontSize=11.sp)
     Row(horizontalArrangement=Arrangement.spacedBy(5.dp)){ listOf("FWD","MID","DEF","GK").forEach{p->FilterChip(selected=position==p,onClick={position=p},label={Text(p)})} }
     Text("Choose your first club",color=BroadcastWhite,fontWeight=FontWeight.Bold)
     Text(TeamCatalog.getById(clubId).name,color=PitchVolt)
    }
    LazyColumn(Modifier.weight(.58f),verticalArrangement=Arrangement.spacedBy(6.dp)){
     items(TeamCatalog.clubs.sortedWith(compareBy({ it.league }, { it.name })),key={it.id}){team->
      Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(if(clubId==team.id) PitchVolt.copy(alpha=.16f) else StadiumCard).border(1.dp,if(clubId==team.id) PitchVolt else StadiumBorder,RoundedCornerShape(10.dp)).clickable{clubId=team.id}.padding(9.dp),verticalAlignment=Alignment.CenterVertically){
       TeamCrest(team,size=38.dp); Spacer(Modifier.width(9.dp))
       Column(Modifier.weight(1f)){Text(team.name,color=BroadcastWhite,fontWeight=FontWeight.Bold);Text("${team.league} • ${team.country}",color=BroadcastMuted,fontSize=11.sp)}
       Text("OVR ${team.ovr}",color=PitchVolt,fontWeight=FontWeight.Bold)
      }
     }
    }
   }
  } else {
   Column(Modifier.fillMaxSize().padding(16.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(StadiumCard).border(1.dp,StadiumBorder,RoundedCornerShape(16.dp)).padding(16.dp),verticalAlignment=Alignment.CenterVertically){
     TeamCrest(club,size=64.dp);Spacer(Modifier.width(14.dp))
     Column(Modifier.weight(1f)){Text(career.playerName,color=BroadcastWhite,fontFamily=DisplayFontFamily,fontWeight=FontWeight.Black,fontSize=24.sp);Text("${career.position} • ${career.nationality} • ${club.name}",color=BroadcastMuted);Text("SEASON ${career.season} • OVR ${career.overall}",color=PitchVolt,fontWeight=FontWeight.Bold)}
    }
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)){
     StatCard("MATCHES",career.appearances.toString(),Modifier.weight(1f));StatCard("GOALS",career.goals.toString(),Modifier.weight(1f));StatCard("ASSISTS",career.assists.toString(),Modifier.weight(1f));StatCard("WAGE","€${career.salaryK}K",Modifier.weight(1f))
    }
    Text("PLAYER DEVELOPMENT",color=PitchVolt,fontWeight=FontWeight.Black,fontSize=18.sp)
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)){StatCard("PACE",career.pace.toString(),Modifier.weight(1f));StatCard("SHOOTING",career.shooting.toString(),Modifier.weight(1f));StatCard("PASSING",career.passing.toString(),Modifier.weight(1f))}
    FcPrimaryButton("PLAY NEXT MATCH",onPlayMatch,Modifier.fillMaxWidth(),icon=Icons.Filled.PlayArrow)
    FcPrimaryButton("TRAIN PLAYER • ${career.trainingPoints} LEFT",onTrain,Modifier.fillMaxWidth(),icon=Icons.Filled.FitnessCenter,containerColor=StadiumCardHigh,contentColor=PitchVolt)
    Text("TRANSFER OFFERS",color=PitchVolt,fontWeight=FontWeight.Black,fontSize=18.sp)
    if(career.transferOffers.isEmpty()) Text("No offers yet. Keep performing to attract clubs.",color=BroadcastMuted)
    career.transferOffers.forEach{offer->Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(StadiumCard).padding(10.dp),verticalAlignment=Alignment.CenterVertically){Text(offer,Modifier.weight(1f),color=BroadcastWhite);TextButton(onClick={onTransfer(offer)}){Text("ACCEPT")}}}
   }
  }
 }
}
@Composable private fun StatCard(label:String,value:String,modifier:Modifier=Modifier){Column(modifier.clip(RoundedCornerShape(10.dp)).background(StadiumCard).padding(10.dp),horizontalAlignment=Alignment.CenterHorizontally){Text(value,color=BroadcastWhite,fontWeight=FontWeight.Black,fontSize=19.sp);Text(label,color=BroadcastMuted,fontSize=9.sp)}}
