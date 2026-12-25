package com.amethystclient.accounts;

import com.google.gson.JsonObject;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.exceptions.AuthenticationException;
import com.mojang.authlib.exceptions.AuthenticationUnavailableException;
import com.mojang.authlib.exceptions.InvalidCredentialsException;
import com.mojang.authlib.minecraft.InsecurePublicKeyException;
import com.mojang.authlib.minecraft.MinecraftProfileTextures;
import com.mojang.authlib.minecraft.SessionService;
import com.mojang.authlib.properties.Property;
import com.mojang.authlib.services.ProfileResult;
import com.mojang.util.UndashedUuid;
import java.net.InetAddress;
import java.util.UUID;

/**
 * Joins servers through TheAltening's session server; everything else (skins, profiles) goes to
 * Mojang's. Since 26.3 authlib gets its URLs from Mojang's discovery document instead of an
 * Environment that names the hosts, so the join request is sent from here.
 */
record AlteningSessionService(SessionService mojang) implements SessionService {
	@Override
	public void joinServer(UUID profileId, String accessToken, String serverId) throws AuthenticationException {
		JsonObject body = new JsonObject();
		body.addProperty("accessToken", accessToken);
		body.addProperty("selectedProfile", UndashedUuid.toString(profileId));
		body.addProperty("serverId", serverId);
		Web.Reply reply = Web.postJson(AlteningLogin.SESSION_HOST + "/session/minecraft/join", body.toString());
		if (reply.ok()) {
			return;
		}
		if (reply.status() == 401 || reply.status() == 403) {
			throw new InvalidCredentialsException("TheAltening: " + reply.detail());
		}
		throw new AuthenticationUnavailableException("TheAltening: " + reply.detail());
	}

	@Override
	public ProfileResult hasJoinedServer(String profileName, String serverId, InetAddress address) throws AuthenticationUnavailableException {
		return mojang.hasJoinedServer(profileName, serverId, address);
	}

	@Override
	public Property getPackedTextures(GameProfile profile) {
		return mojang.getPackedTextures(profile);
	}

	@Override
	public MinecraftProfileTextures unpackTextures(Property packedTextures) {
		return mojang.unpackTextures(packedTextures);
	}

	@Override
	public ProfileResult fetchProfile(UUID profileId, boolean requireSecure) {
		return mojang.fetchProfile(profileId, requireSecure);
	}

	@Override
	public String getSecurePropertyValue(Property property) throws InsecurePublicKeyException {
		return mojang.getSecurePropertyValue(property);
	}
}
