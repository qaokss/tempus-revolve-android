import { mkdirSync, writeFileSync } from "node:fs";
import { deflateSync } from "node:zlib";

// Temporary exterior. The main façade is +Z, Y is up, the origin is the center of the footprint.
const wall = [0.44, 0.29, 0.16];
const trim = [0.68, 0.53, 0.32];
const roof = [0.12, 0.17, 0.15];
const glass = [0.045, 0.09, 0.084];
const foundation = [0.29, 0.24, 0.18];
const positions = [];
const normals = [];
const colors = [];

const subtract = (a, b) => a.map((value, axis) => value - b[axis]);
const cross = ([a, b, c], [d, e, f]) => [b * f - c * e, c * d - a * f, a * e - b * d];
const dot = (a, b) => a.reduce((value, item, axis) => value + item * b[axis], 0);
const unit = (a) => a.map((value) => value / Math.hypot(...a));

function face(points, color) {
    for (let i = 1; i < points.length - 1; i++) {
        const [a, b, c] = [points[0], points[i], points[i + 1]];
        const normal = unit(cross(subtract(b, a), subtract(c, a)));
        for (const point of [a, b, c]) {
            positions.push(...point);
            normals.push(...normal);
            colors.push(...color);
        }
    }
}

function prism(outline, back, front, color) {
    const near = outline.map(([x, y]) => [x, y, front]);
    const far = outline.map(([x, y]) => [x, y, back]);
    face(near, color);
    face([...far].reverse(), color);
    for (let i = 0; i < outline.length; i++) {
        const j = (i + 1) % outline.length;
        face([far[i], far[j], near[j], near[i]], color);
    }
}

function box(x, y, z, width, height, depth, color) {
    const l = x - width / 2;
    const r = x + width / 2;
    prism([[l, y], [r, y], [r, y + height], [l, y + height]], z - depth / 2, z + depth / 2, color);
}

function opening(x, y, z, width, height) {
    const outline = (w, h, b) => {
        const points = [[x - w / 2, b], [x + w / 2, b]];
        for (let i = 0; i <= 10; i++) {
            const angle = Math.PI * i / 10;
            points.push([x + Math.cos(angle) * w / 2, b + h - w / 2 + Math.sin(angle) * w / 2]);
        }
        return points;
    };
    prism(outline(width + 0.26, height + 0.30, y - 0.12), z - 0.04, z + 0.12, trim);
    prism(outline(width, height, y), z + 0.11, z + 0.15, glass);
    box(x, y, z + 0.17, 0.10, height - 0.12, 0.05, trim);
    box(x, y + height - width / 2, z + 0.17, width, 0.09, 0.05, trim);
}

function oculus(x, y, z) {
    for (const [radius, color, front] of [[0.54, trim, z + 0.10], [0.39, glass, z + 0.14]]) {
        const outline = Array.from({ length: 14 }, (_, i) => {
            const angle = Math.PI * 2 * i / 14;
            return [x + radius * Math.cos(angle), y + radius * Math.sin(angle)];
        });
        prism(outline, z - 0.03, front, color);
    }
}

box(0, 0, -0.4, 20, 0.45, 44.2, foundation);
box(0, 0.45, -0.65, 19.4, 10.1, 43.7, wall);
box(0, 0.45, 21.6, 7.0, 10.1, 1.65, wall);
for (const [y, h] of [[0.44, 0.26], [3.91, 0.24], [4.21, 0.19], [9.84, 0.22], [10.28, 0.36]]) {
    box(0, y, -0.65, 19.93, h, 44.0, trim);
    box(0, y, 22.0, 7.46, h, 1.08, trim);
}
box(0, 10.64, 21.15, 19.5, 0.59, 0.42, wall);
box(0, 11.22, 21.15, 19.7, 0.18, 0.52, trim);
prism([[-9.65, 10.49], [9.65, 10.49], [0, 14.80]], -21.9, 20.8, roof);
prism([[-8.7, 10.49], [8.7, 10.49], [0, 14.12]], 20.80, 20.84, wall);
const gable = [[-3.65, 10.58], [3.65, 10.58], [3.30, 11.93], [2.15, 13.22], [0, 13.77], [-2.15, 13.22], [-3.30, 11.93]];
prism(gable, 19.3, 22.15, trim);
oculus(0, 12.62, 22.15);

for (const x of [-9.1, -7.85, -3.0, -1.66, 1.66, 3.0, 7.85, 9.1]) {
    const z = Math.abs(x) < 3.1 ? 22.43 : 21.34;
    box(x, 4.3, z, 0.39, 5.44, 0.25, trim);
    box(x, 4.3, z, 0.55, 0.39, 0.39, trim);
    box(x, 9.51, z, 0.56, 0.24, 0.38, trim);
}
for (const x of [-6.4, -4.55, 4.55, 6.4]) {
    opening(x, 4.62, 21.23, 1.17, 2.87);
    opening(x, 0.9, 21.23, 1.06, 2.37);
    oculus(x, 8.95, 21.23);
}
for (const x of [-2.42, 2.42]) {
    oculus(x, 8.95, 22.43);
    opening(x, 0.78, 22.43, 1.09, 2.61);
}
opening(0, 4.47, 22.43, 2.35, 3.79);
box(0, 0.46, 22.45, 2.68, 3.0, 0.13, trim);
box(0, 0.47, 22.54, 2.34, 2.67, 0.11, glass);
box(0, 3.87, 22.68, 3.11, 0.29, 1.28, trim);
box(0, 4.62, 23.26, 3.11, 0.11, 0.20, trim);
for (let i = -7; i <= 7; i++) {
    box(i * 0.21, 4.16, 23.24, 0.065, 0.50, 0.11, trim);
}
for (const side of [-1, 1]) {
    for (let i = 0; i < 11; i++) {
        for (const y of [1.02, 4.67, 8.07]) {
            const z = -19.8 + 3.8 * i;
            box(side * 9.71, y, z, 0.09, 1.46, 0.94, trim);
            box(side * 9.77, y + 0.09, z, 0.06, 1.25, 0.75, glass);
        }
    }
}

const streams = [positions, normals, colors].map((values) => {
    const bytes = Buffer.alloc(values.length * 4);
    values.forEach((value, index) => bytes.writeFloatLE(value, index * 4));
    return bytes;
});
const binary = Buffer.concat(streams);
const axes = [0, 1, 2].map((axis) => positions.filter((_, index) => index % 3 === axis));
const document = {
    asset: { version: "2.0", generator: "Tempus Revolve temporary theatre generator" },
    scene: 0,
    scenes: [{ nodes: [0] }],
    nodes: [{ name: "Temporary Dundjerski Theatre", mesh: 0 }],
    meshes: [{ primitives: [{ attributes: { POSITION: 0, NORMAL: 1, COLOR_0: 2 }, material: 0 }] }],
    materials: [{ pbrMetallicRoughness: { metallicFactor: 0, roughnessFactor: 0.88 } }],
    buffers: [{ byteLength: binary.length }],
    bufferViews: streams.map((bytes, index) => ({
        buffer: 0, byteOffset: index * streams[0].length, byteLength: bytes.length, target: 34962,
    })),
    accessors: streams.map((_, index) => ({
        bufferView: index, componentType: 5126, count: positions.length / 3, type: "VEC3",
        ...(index === 0 ? {
            min: axes.map((values) => Math.fround(Math.min(...values))),
            max: axes.map((values) => Math.fround(Math.max(...values))),
        } : {}),
    })),
};
const json = Buffer.from(JSON.stringify(document));
const padded = Buffer.concat([json, Buffer.alloc((4 - json.length % 4) % 4, 0x20)]);
const header = Buffer.alloc(12);
header.write("glTF");
header.writeUInt32LE(2, 4);
header.writeUInt32LE(header.length + 16 + padded.length + binary.length, 8);

function glbChunk(data, type) {
    const chunkHeader = Buffer.alloc(8);
    chunkHeader.writeUInt32LE(data.length);
    chunkHeader.writeUInt32LE(type, 4);
    return Buffer.concat([chunkHeader, data]);
}

const placeholder = new URL("../.android-local/placeholder/", import.meta.url);
mkdirSync(placeholder, { recursive: true });
writeFileSync(
    new URL("dunderski_theatre.glb", placeholder),
    Buffer.concat([header, glbChunk(padded, 0x4e4f534a), glbChunk(binary, 0x004e4942)])
);

// Orthographic, depth-tested still of the same mesh for the offline card.
const width = 800;
const height = 494;
const pixels = Buffer.alloc((width * 3 + 1) * height);
const depth = new Float32Array(width * height).fill(-Infinity);
const camera = unit([-0.65, 0.46, 0.83]);
const right = unit(cross([0, 1, 0], camera));
const up = cross(camera, right);
const light = unit([-0.65, 1.0, 0.8]);
const project = (p) => [width / 2 + dot(p, right) * 13, height * 0.72 - dot(p, up) * 13, dot(p, camera)];
for (let y = 0; y < height; y++) {
    for (let x = 0; x < width; x++) {
        const glow = Math.max(0, 1 - Math.hypot((x - 380) / 550, (y - 185) / 400));
        const p = y * (width * 3 + 1) + x * 3 + 1;
        pixels[p] = 22 + 35 * glow;
        pixels[p + 1] = 43 + 41 * glow;
        pixels[p + 2] = 36 + 37 * glow;
    }
}

function edge([ax, ay], [bx, by], x, y) {
    return (bx - ax) * (y - ay) - (by - ay) * (x - ax);
}

for (let i = 0; i < positions.length; i += 9) {
    const normal = normals.slice(i, i + 3);
    if (dot(normal, camera) <= 0) continue;
    const [a, b, c] = [i, i + 3, i + 6].map((offset) => project(positions.slice(offset, offset + 3)));
    const area = edge(a, b, c[0], c[1]);
    const shade = 0.44 + 0.60 * Math.max(0, dot(normal, light));
    const color = colors.slice(i, i + 3).map((channel) => Math.min(255, 255 * (shade * channel) ** (1 / 2.2)));
    const minX = Math.max(0, Math.floor(Math.min(a[0], b[0], c[0])));
    const maxX = Math.min(width - 1, Math.ceil(Math.max(a[0], b[0], c[0])));
    const minY = Math.max(0, Math.floor(Math.min(a[1], b[1], c[1])));
    const maxY = Math.min(height - 1, Math.ceil(Math.max(a[1], b[1], c[1])));
    for (let y = minY; y <= maxY; y++) {
        for (let x = minX; x <= maxX; x++) {
            const wa = edge(b, c, x + 0.5, y + 0.5) / area;
            const wb = edge(c, a, x + 0.5, y + 0.5) / area;
            const wc = 1 - wa - wb;
            const z = wa * a[2] + wb * b[2] + wc * c[2];
            const index = y * width + x;
            if (wa < 0 || wb < 0 || wc < 0 || z <= depth[index]) continue;
            depth[index] = z;
            const p = y * (width * 3 + 1) + x * 3 + 1;
            pixels.set(color, p);
        }
    }
}

function pngChunk(type, data) {
    const namedData = Buffer.concat([Buffer.from(type), data]);
    let crc = 0xffffffff;
    for (const byte of namedData) {
        crc ^= byte;
        for (let bit = 0; bit < 8; bit++) {
            crc = (crc >>> 1) ^ (crc & 1 ? 0xedb88320 : 0);
        }
    }
    const length = Buffer.alloc(4);
    const checksum = Buffer.alloc(4);
    length.writeUInt32BE(data.length);
    checksum.writeUInt32BE((crc ^ 0xffffffff) >>> 0);
    return Buffer.concat([length, namedData, checksum]);
}

const imageHeader = Buffer.alloc(13);
imageHeader.writeUInt32BE(width);
imageHeader.writeUInt32BE(height, 4);
imageHeader[8] = 8;
imageHeader[9] = 2;
writeFileSync(new URL("theatre_preview.png", placeholder), Buffer.concat([
    Buffer.from([137, 80, 78, 71, 13, 10, 26, 10]),
    pngChunk("IHDR", imageHeader),
    pngChunk("IDAT", deflateSync(pixels)),
    pngChunk("IEND", Buffer.alloc(0)),
]));
