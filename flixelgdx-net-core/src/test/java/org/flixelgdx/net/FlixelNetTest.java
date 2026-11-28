/*
 * MIT License
 *
 * Copyright (c) 2026 stringdotjar
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */
package org.flixelgdx.net;

import org.flixelgdx.Flixel;
import org.flixelgdx.FlixelManagers;
import org.flixelgdx.net.message.FlixelNetProtocol;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FlixelNetTest {

  private FlixelNetSession host;
  private FlixelNetSession client;

  @BeforeEach
  void setUp() {
    host = new FlixelNetSession(new FlixelNetProtocol("test", 1));
    client = new FlixelNetSession(new FlixelNetProtocol("test", 1));
  }

  @AfterEach
  void tearDown() {
    FlixelNet.detach(host);
    FlixelNet.detach(client);
    host.close();
    client.close();
  }

  @Test
  void attachRegistersOneManagerUntilTheLastDetach() {
    int before = Flixel.managers.getSize();

    FlixelNet.attach(host);
    FlixelNet.attach(client);
    FlixelNet.attach(client);
    assertTrue(Flixel.managers.contains(FlixelNet.getManager()));
    assertEquals(before + 1, Flixel.managers.getSize());

    FlixelNet.detach(host);
    assertTrue(Flixel.managers.contains(FlixelNet.getManager()), "a session is still attached");

    FlixelNet.detach(client);
    assertFalse(Flixel.managers.contains(FlixelNet.getManager()));
    assertEquals(before, Flixel.managers.getSize());
  }

  @Test
  void theManagerRunsAttachedSessionsWhileTheGameIsPaused() {
    FlixelManagers managers = new FlixelManagers();
    managers.add(FlixelNet.getManager());
    FlixelNet.joinLocal(host, client);
    FlixelNet.attach(host);
    FlixelNet.attach(client);

    for (int i = 0; i < 3; i++) {
      managers.preUpdate(0.01f, true);
    }

    assertEquals(FlixelNetSessionState.JOINED, client.getState());
    assertEquals(1, host.getPeerCount());
  }

  @Test
  void theManagerIsNotPausableAndHasAProfilerName() {
    FlixelManagers.Manager manager = FlixelNet.getManager();
    assertFalse(manager.isPausable());
    assertEquals("net.sessions", manager.getName());
  }
}
