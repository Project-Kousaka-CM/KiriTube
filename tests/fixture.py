"""Serve a local Invidious registry and video for the emulator smoke test."""

import argparse
import json
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from pathlib import Path
from urllib.parse import urlsplit, parse_qs


class Fixture(BaseHTTPRequestHandler):
    def do_GET(self):
        url = urlsplit(self.path)
        thumb = {"url": "/thumb.png"}
        video = dict(type="video", videoId="kiritube123", title="Fixture clip", author="Test channel",
                     videoThumbnails=[thumb] * 5, authorThumbnails=[thumb] * 3, authorId="UCtest",
                     lengthSeconds=12, viewCount=1, published=1, description="ICS media test",
                     likeCount=0, subCountText="0", formatStreams=[{"url": "/clip.mp4"}], recommendedVideos=[])
        if url.path == "/clip.mp4":
            data = self.server.clip
            start = int(self.headers.get("Range", "bytes=0-").split("=")[1].split("-")[0])
            self.send_response(206 if "Range" in self.headers else 200)
            self.send_header("Accept-Ranges", "bytes")
            if "Range" in self.headers:
                self.send_header("Content-Range", "bytes %d-%d/%d" % (start, len(data) - 1, len(data)))
            self.send_header("Content-Type", "video/mp4")
            data = data[start:]
        elif url.path.endswith("thumb.png"):
            self.send_response(200)
            self.send_header("Content-Type", "image/png")
            data = self.server.thumb
        else:
            if url.path == "/registry":
                result = dict(invidious=["http://10.0.2.2:18414"], yt2009=[], piped=[], typetype=[], ytapilegacy=[])
            elif url.path.startswith("/api/v1/playlists/"):
                result = {"videos": [dict(video, title="Popular clip")]}
            elif url.path == "/api/v1/search" and parse_qs(url.query).get("q") == ["test clip"]:
                result = [video]
            elif url.path == "/api/v1/search/suggestions":
                result = {"suggestions": ["test clip"]}
            elif url.path == "/api/v1/videos/kiritube123":
                result = video
            elif url.path == "/api/v1/comments/kiritube123":
                result = {"comments": []}
            else:
                self.send_error(404)
                return
            data = json.dumps(result).encode()
            self.send_response(200)
            self.send_header("Content-Type", "application/json")
        self.send_header("Content-Length", str(len(data)))
        self.end_headers()
        self.wfile.write(data)


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("clip", type=Path, help="Path to an ICS-compatible H.264 MP4")
    server = ThreadingHTTPServer(("127.0.0.1", 18414), Fixture)
    server.clip = parser.parse_args().clip.read_bytes()
    server.thumb = (Path(__file__).resolve().parents[1] / "app/src/main/res/drawable/ic_like.png").read_bytes()
    server.serve_forever()
