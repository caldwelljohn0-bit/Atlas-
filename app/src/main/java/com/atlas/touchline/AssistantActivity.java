package com.atlas.touchline;
import android.app.*;import android.os.*;import android.content.*;import android.net.Uri;import android.speech.RecognizerIntent;import android.speech.tts.TextToSpeech;import android.widget.*;import java.util.*;import org.json.JSONObject;
public class AssistantActivity extends Activity {
 LinearLayout root;EditText input;TextView output;TextToSpeech tts;boolean ready,closed;Map<String,String> memories=new HashMap<>();android.content.SharedPreferences prefs;
 void button(String title,Runnable action){Button b=new Button(this);b.setText(title);root.addView(b);b.setOnClickListener(v->action.run());}
 @Override public void onCreate(Bundle b){super.onCreate(b);ScrollView sc=new ScrollView(this);root=new LinearLayout(this);root.setOrientation(1);root.setPadding(24,40,24,24);sc.addView(root);setContentView(sc);prefs=getSharedPreferences("atlas_memory",MODE_PRIVATE);
 try{JSONObject j=new JSONObject(prefs.getString("data","{}"));Iterator<String> it=j.keys();while(it.hasNext()){String k=it.next();memories.put(k,j.getString(k));}}catch(Exception e){memories.clear();}
 output=new TextView(this);output.setText("ATLAS assistant preview. Tap Talk, then say Hey Atlas followed by your command. Memory stays on this device. Speech recognition may use your configured Android provider.");root.addView(output);
 input=new EditText(this);input.setHint("Remember my preferred voice is British");root.addView(input);
 button("Talk to ATLAS",()->{try{Intent i=new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);i.putExtra(RecognizerIntent.EXTRA_LANGUAGE,"en-GB");i.putExtra(RecognizerIntent.EXTRA_PROMPT,"Hey ATLAS…");startActivityForResult(i,9);}catch(Exception e){output.setText("Speech recognition unavailable. Type instead.");}});
 button("Send typed command",()->respond(input.getText().toString()));button("List saved memories",()->respond("list memories"));
 button("Clear all memories",()->new AlertDialog.Builder(this).setMessage("Delete all local ATLAS memories?").setPositiveButton("Delete",(d,w)->{if(prefs.edit().remove("data").commit()){memories.clear();show("All local memories cleared.");}else show("Could not save deletion.");}).setNegativeButton("Cancel",null).show());
 button("Ask ChatGPT (opens app or browser)",()->{try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://chatgpt.com/")));}catch(Exception e){show("Cannot open ChatGPT.");}});
 tts=new TextToSpeech(this,s->{if(!closed&&tts!=null&&s==TextToSpeech.SUCCESS){ready=tts.setLanguage(Locale.UK)>=0;if(!ready)ready=tts.setLanguage(Locale.US)>=0;}});
 }
 void respond(String s){Map<String,String> copy=new HashMap<>(memories);MemoryEngine.Reply r=MemoryEngine.answer(s,copy);if(r.changed){if(!prefs.edit().putString("data",new JSONObject(copy).toString()).commit()){show("Could not save memory.");return;}memories=copy;}show(r.text);}
 void show(String s){output.setText(s);if(ready&&tts!=null)tts.speak(s,TextToSpeech.QUEUE_FLUSH,null,"atlas-"+SystemClock.elapsedRealtime());}
 @Override protected void onActivityResult(int request,int code,Intent data){super.onActivityResult(request,code,data);if(request==9&&code==RESULT_OK&&data!=null){ArrayList<String> a=data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);if(a!=null&&!a.isEmpty()){input.setText(a.get(0));respond(a.get(0));}}}
 @Override protected void onDestroy(){closed=true;if(tts!=null){tts.stop();tts.shutdown();}super.onDestroy();}
}