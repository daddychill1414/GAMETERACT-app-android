import { serve } from "https://deno.land/std@0.168.0/http/server.ts";
import { createClient } from "https://esm.sh/@supabase/supabase-js@2.38.0";
import { GoogleAuth } from "npm:google-auth-library@9.4.1";

// We use the modern HTTP v1 API because Google is disabling the legacy API for new projects.
// You need to set FIREBASE_SERVICE_ACCOUNT as a stringified JSON secret in Supabase.
const FIREBASE_SERVICE_ACCOUNT_STR = Deno.env.get("FIREBASE_SERVICE_ACCOUNT") ?? "{}";
const supabaseUrl = Deno.env.get("SUPABASE_URL") ?? "";
const supabaseServiceKey = Deno.env.get("SUPABASE_SERVICE_ROLE_KEY") ?? "";

const supabase = createClient(supabaseUrl, supabaseServiceKey);

async function getAccessToken(): Promise<string> {
  try {
    const credentials = JSON.parse(FIREBASE_SERVICE_ACCOUNT_STR);
    const auth = new GoogleAuth({
      credentials,
      scopes: ["https://www.googleapis.com/auth/firebase.messaging"]
    });
    const client = await auth.getClient();
    const accessToken = await client.getAccessToken();
    return accessToken.token || "";
  } catch (err) {
    console.error("Error generating Google Auth token:", err);
    return "";
  }
}

serve(async (req) => {
  try {
    const payload = await req.json();

    if (payload.type === "INSERT" && payload.table === "messages") {
      const { match_id, sender_id, text } = payload.record;

      const { data: matchData, error: matchError } = await supabase
        .from("matches")
        .select("users")
        .eq("match_id", match_id)
        .single();

      if (matchError || !matchData) throw new Error("Match not found");

      const recipientId = matchData.users.find((id: string) => id !== sender_id);
      if (!recipientId) throw new Error("Recipient not found");

      const { data: senderData } = await supabase
        .from("users")
        .select("gamerTag")
        .eq("uid", sender_id)
        .single();

      const senderName = senderData?.gamerTag || "Someone";

      const { data: tokenData } = await supabase
        .from("fcm_tokens")
        .select("token")
        .eq("user_id", recipientId)
        .single();

      if (tokenData && tokenData.token) {
        const accessToken = await getAccessToken();
        const credentials = JSON.parse(FIREBASE_SERVICE_ACCOUNT_STR);
        const projectId = credentials.project_id;

        const fcmResponse = await fetch(`https://fcm.googleapis.com/v1/projects/${projectId}/messages:send`, {
          method: "POST",
          headers: {
            "Content-Type": "application/json",
            "Authorization": `Bearer ${accessToken}`
          },
          body: JSON.stringify({
            message: {
              token: tokenData.token,
              notification: {
                title: `New message from ${senderName}`,
                body: text
              },
              data: {
                matchId: match_id
              }
            }
          })
        });

        const fcmResult = await fcmResponse.json();
        return new Response(JSON.stringify({ success: true, fcmResult }), { status: 200 });
      } else {
        return new Response(JSON.stringify({ success: false, message: "No FCM token for user" }), { status: 200 });
      }
    }

    return new Response(JSON.stringify({ success: true, message: "Ignored non-insert event" }), { status: 200 });

  } catch (error: any) {
    console.error("Error sending push notification:", error);
    return new Response(JSON.stringify({ error: error.message }), { status: 500 });
  }
});
