INSERT INTO plans(code,name,price,duration_days,features,card_limit)
VALUES ('basic','Gói Riêng',149000,365,'{"perks": ["1 thiệp cho nhà trai hoặc nhà gái", "Làm hộ trọn gói, sửa đến khi ưng", "Tối đa 20 ảnh cưới, nhạc nền", "Mừng cưới QR, nhận lời chúc", "Link dùng 12 tháng"], "highlight": false}',1)
ON CONFLICT(code) WHERE NOT deleted_flag DO NOTHING;
INSERT INTO plans(code,name,price,duration_days,features,card_limit)
VALUES ('standard','Gói Đôi',199000,730,'{"perks": ["1 thiệp chung đủ thông tin 2 nhà", "Tất cả quyền lợi Gói Riêng", "Album không giới hạn ảnh", "Chọn nhạc nền riêng", "Link dùng 2 năm"], "highlight": true}',1)
ON CONFLICT(code) WHERE NOT deleted_flag DO NOTHING;
INSERT INTO plans(code,name,price,duration_days,features,card_limit)
VALUES ('premium','Gói Trọn bộ',249000,NULL,'{"perks": ["2 thiệp riêng nhà trai + nhà gái (khác mẫu được)", "Tất cả quyền lợi Gói Đôi", "Link ghi tên từng khách mời", "Đổi màu, hoạ tiết theo ý", "Lưu thiệp trọn đời"], "highlight": false}',2)
ON CONFLICT(code) WHERE NOT deleted_flag DO NOTHING;
-- Chỉ khởi tạo phiên bản cho mẫu mới, không ghi đè dữ liệu quản trị.
DO $seed$
DECLARE item jsonb; tid bigint; vid bigint; prefix text;
BEGIN
 FOR item IN SELECT value FROM jsonb_array_elements($catalog$ [
  {
    "id": "wek-xuan",
    "name": "Xuân · Linh Lan",
    "tagline": "Trắng ngà xám bạc, hoa lan dập nổi",
    "description": "Bộ thiệp mùa xuân trên phong bì giấy trắng hoa lan dập nổi, dấu sáp ngà hoa lan. Bìa poster tạp chí, album lưới ảnh kiểu tạp chí, đếm ngày trên tờ lịch cổ điển và vé mừng cưới lật ra mã QR.",
    "tags": [
      "Bốn mùa",
      "Pastel"
    ],
    "colors": [
      "#736b64",
      "#e6e3e0",
      "#fcf8f6"
    ],
    "price": 399000,
    "views": 2480,
    "badge": "Mới",
    "url": "invitations/wek-xuan/index.html",
    "poster": "invitations/wek-xuan/assets/img/image10.jpg",
    "preview": {
      "openSelector": "#gate-seal",
      "openDelay": 3200
    },
    "features": [
      "Cổng phong bì dập nổi, dấu sáp",
      "Hero poster tạp chí",
      "Album lưới tạp chí",
      "Đếm ngày trên lịch cổ điển",
      "Vé mừng cưới lật mã QR",
      "Lời chúc trong phong bì"
    ],
    "editor": {
      "sections": {
        "couple": "top",
        "cover": "top",
        "letter": "#letter",
        "album": "#album",
        "event": "#info",
        "places": "#info",
        "countdown": "#countdown",
        "story": null,
        "gift": "#gift",
        "thanks": "footer.thanks",
        "settings": "top"
      },
      "max": {
        "countdown": 4
      }
    },
    "data": {
      "schemaVersion": 2,
      "theme": "xuan",
      "site": {
        "title": "{groom} & {bride} - Wedding Invitation",
        "description": "Thiệp mời cưới {groom} & {bride} — {dateHuman}."
      },
      "couple": {
        "groom": {
          "name": "Minh Quân",
          "parents": {
            "father": "Trần Văn Hải",
            "mother": "Lê Thị Thu"
          },
          "address": [
            "Số 18 Lê Lợi,",
            "Phường Hội An, Quảng Nam"
          ]
        },
        "bride": {
          "name": "Ngọc Diệp",
          "parents": {
            "father": "Nguyễn Đức Thành",
            "mother": "Phạm Thị Hạnh"
          },
          "address": [
            "Số 42 Trần Phú,",
            "Phường Minh An, Quảng Nam"
          ]
        }
      },
      "event": {
        "date": "2027-03-14",
        "time": "10:30",
        "countdownTime": "09:00",
        "lunarDate": "(Tức ngày 07/02 năm Đinh Mùi)",
        "venue": "Trung tâm tiệc cưới Hoa Viên",
        "city": null,
        "schedule": [
          {
            "label": "Đón khách",
            "time": "08:30"
          },
          {
            "label": "Lễ thành hôn",
            "time": "09:00"
          },
          {
            "label": "Khai tiệc",
            "time": "10:30"
          }
        ],
        "ceremonies": {
          "groom": null,
          "bride": null
        }
      },
      "locations": [
        {
          "side": "groom",
          "label": "Trung tâm tiệc cưới Hoa Viên",
          "address": "Số 5 Nguyễn Tất Thành, Hội An, Quảng Nam",
          "mapUrl": ""
        }
      ],
      "stories": {
        "groom": {
          "role": "Trưởng Nam",
          "text": "Từ ngày có em, mùa xuân ở lại mãi bên anh.",
          "image": "./assets/img/groom.jpg",
          "imageAlt": "Chú rể Minh Quân"
        },
        "bride": {
          "role": "Út Nữ",
          "text": "Em gật đầu, vì bên anh mọi ngày đều dịu dàng.",
          "image": "./assets/img/bride.jpg",
          "imageAlt": "Cô dâu Ngọc Diệp"
        }
      },
      "timeline": [],
      "images": {
        "envelope": null,
        "heroSlides": [
          {
            "src": "./assets/img/image10.jpg",
            "alt": "Ảnh cưới 1"
          },
          {
            "src": "./assets/img/image2.jpg",
            "alt": "Ảnh cưới 2"
          },
          {
            "src": "./assets/img/image12.jpg",
            "alt": "Ảnh cưới 3"
          },
          {
            "src": "./assets/img/image7.jpg",
            "alt": "Ảnh cưới 4"
          }
        ],
        "introduction": "./assets/img/image4.jpg",
        "gallery": [
          "./assets/img/image2.jpg",
          "./assets/img/image3.jpg",
          "./assets/img/image4.jpg",
          "./assets/img/image5.jpg",
          "./assets/img/image6.jpg",
          "./assets/img/image7.jpg",
          "./assets/img/image8.jpg",
          "./assets/img/image9.jpg",
          "./assets/img/image10.jpg",
          "./assets/img/image11.jpg",
          "./assets/img/image12.jpg",
          "./assets/img/hero1.jpg",
          "./assets/img/hero2.jpg",
          "./assets/img/hero3.jpg",
          "./assets/img/hero4.jpg"
        ],
        "countdownMain": {
          "src": "./assets/img/image5.jpg",
          "alt": "Ảnh cưới"
        },
        "countdown": [
          "./assets/img/hero1.jpg",
          "./assets/img/hero2.jpg",
          "./assets/img/hero3.jpg",
          "./assets/img/image4.jpg"
        ],
        "calendar": null,
        "thanks": "./assets/img/image7.jpg"
      },
      "gift": {
        "groom": {
          "holder": "TRAN MINH QUAN",
          "bank": "Vietcombank",
          "accountNumber": "0071000456789",
          "qr": "./assets/img/qr-groom.png"
        },
        "bride": {
          "holder": "NGUYEN NGOC DIEP",
          "bank": "Techcombank",
          "accountNumber": "19034567812345",
          "qr": "./assets/img/qr-bride.png"
        }
      },
      "music": {
        "audio": "./assets/music/vaycuoi.mp3",
        "icon": null
      },
      "rsvp": {
        "endpoint": ""
      }
    }
  },
  {
    "id": "wek-ha",
    "name": "Hạ · Sen Nhỏ",
    "tagline": "Navy hoa viền chỉ vàng, sen và chuồn chuồn",
    "description": "Bộ thiệp mùa hạ trên phong bì navy in hoa viền chỉ vàng, dấu sáp ngà. Cùng bố cục bộ Bốn mùa: album lưới tạp chí, lịch cổ điển, vé mừng cưới lật QR.",
    "tags": [
      "Bốn mùa",
      "Hiện đại"
    ],
    "colors": [
      "#26324c",
      "#d6dbe2",
      "#f8fbfa"
    ],
    "price": 399000,
    "views": 1935,
    "url": "invitations/wek-ha/index.html",
    "poster": "invitations/wek-ha/assets/img/image17.jpg",
    "preview": {
      "openSelector": "#gate-seal",
      "openDelay": 3200
    },
    "features": [
      "Cổng phong bì dập nổi, dấu sáp",
      "Hero poster tạp chí",
      "Album lưới tạp chí",
      "Đếm ngày trên lịch cổ điển",
      "Vé mừng cưới lật mã QR",
      "Lời chúc trong phong bì"
    ],
    "editor": {
      "sections": {
        "couple": "top",
        "cover": "top",
        "letter": "#letter",
        "album": "#album",
        "event": "#info",
        "places": "#info",
        "countdown": "#countdown",
        "story": null,
        "gift": "#gift",
        "thanks": "footer.thanks",
        "settings": "top"
      },
      "max": {
        "countdown": 4
      }
    },
    "data": {
      "schemaVersion": 2,
      "theme": "ha",
      "site": {
        "title": "{groom} & {bride} - Wedding Invitation",
        "description": "Thiệp mời cưới {groom} & {bride} — {dateHuman}."
      },
      "couple": {
        "groom": {
          "name": "Đức Anh",
          "parents": {
            "father": "Phạm Quốc Bảo",
            "mother": "Ngô Thị Mai"
          },
          "address": [
            "Số 27 Hoàng Diệu,",
            "Quận Hải Châu, Đà Nẵng"
          ]
        },
        "bride": {
          "name": "Thanh Hà",
          "parents": {
            "father": "Lê Văn Phúc",
            "mother": "Đỗ Thị Hương"
          },
          "address": [
            "Số 9 Bạch Đằng,",
            "Quận Sơn Trà, Đà Nẵng"
          ]
        }
      },
      "event": {
        "date": "2027-06-19",
        "time": "10:30",
        "countdownTime": "09:00",
        "lunarDate": "(Tức ngày 15/05 năm Đinh Mùi)",
        "venue": "Nhà hàng Sen Hồ",
        "city": null,
        "schedule": [
          {
            "label": "Đón khách",
            "time": "08:30"
          },
          {
            "label": "Lễ thành hôn",
            "time": "09:00"
          },
          {
            "label": "Khai tiệc",
            "time": "10:30"
          }
        ],
        "ceremonies": {
          "groom": null,
          "bride": null
        }
      },
      "locations": [
        {
          "side": "groom",
          "label": "Nhà hàng Sen Hồ",
          "address": "Số 88 Võ Nguyên Giáp, Sơn Trà, Đà Nẵng",
          "mapUrl": ""
        }
      ],
      "stories": {
        "groom": {
          "role": "Trưởng Nam",
          "text": "Anh muốn cùng em đi qua thật nhiều mùa hạ.",
          "image": "./assets/img/image2.jpg",
          "imageAlt": "Chú rể Đức Anh"
        },
        "bride": {
          "role": "Út Nữ",
          "text": "Có anh, mùa hè nào cũng trong xanh.",
          "image": "./assets/img/image3.jpg",
          "imageAlt": "Cô dâu Thanh Hà"
        }
      },
      "timeline": [],
      "images": {
        "envelope": null,
        "heroSlides": [
          {
            "src": "./assets/img/image17.jpg",
            "alt": "Ảnh cưới 1"
          },
          {
            "src": "./assets/img/image11.jpg",
            "alt": "Ảnh cưới 2"
          },
          {
            "src": "./assets/img/image24-portrait.jpg",
            "alt": "Ảnh cưới 3"
          },
          {
            "src": "./assets/img/image7.jpg",
            "alt": "Ảnh cưới 4"
          }
        ],
        "introduction": "./assets/img/image16-portrait.jpg",
        "gallery": [
          "./assets/img/image17.jpg",
          "./assets/img/image11.jpg",
          "./assets/img/image10.jpg",
          "./assets/img/image12.jpg",
          "./assets/img/image15-portrait.jpg",
          "./assets/img/image16-portrait.jpg",
          "./assets/img/image4.jpg",
          "./assets/img/image5.jpg",
          "./assets/img/image9.jpg",
          "./assets/img/image7.jpg",
          "./assets/img/image19.jpg",
          "./assets/img/image23-portrait.jpg",
          "./assets/img/image24-portrait.jpg",
          "./assets/img/image3.jpg"
        ],
        "countdownMain": {
          "src": "./assets/img/image16-portrait.jpg",
          "alt": "Ảnh cưới"
        },
        "countdown": [
          "./assets/img/image10.jpg",
          "./assets/img/image4.jpg",
          "./assets/img/image9.jpg",
          "./assets/img/image5.jpg"
        ],
        "calendar": null,
        "thanks": "./assets/img/image7.jpg"
      },
      "gift": {
        "groom": {
          "holder": "PHAM DUC ANH",
          "bank": "MB Bank",
          "accountNumber": "0886123456789",
          "qr": "./assets/img/qr-groom.png"
        },
        "bride": {
          "holder": "LE THANH HA",
          "bank": "ACB",
          "accountNumber": "24681357",
          "qr": "./assets/img/qr-bride.png"
        }
      },
      "music": {
        "audio": "./assets/music/vaycuoi.mp3",
        "icon": null
      },
      "rsvp": {
        "endpoint": ""
      }
    }
  },
  {
    "id": "wek-thu",
    "name": "Thu · Cúc Vàng",
    "tagline": "Xanh xô thơm thanh nhã, cúc và lá phong",
    "description": "Bộ thiệp mùa thu trên phong bì giấy kem cành lá xanh xô thơm, dấu sáp ngà. Cùng bố cục bộ Bốn mùa, hợp tiệc cưới cuối năm.",
    "tags": [
      "Bốn mùa",
      "Cổ điển"
    ],
    "colors": [
      "#5c6a55",
      "#dee3dd",
      "#fcf8f3"
    ],
    "price": 399000,
    "views": 3120,
    "badge": "Bán chạy",
    "url": "invitations/wek-thu/index.html",
    "poster": "invitations/wek-thu/assets/img/gallery-image11.jpg",
    "preview": {
      "openSelector": "#gate-seal",
      "openDelay": 3200
    },
    "features": [
      "Cổng phong bì dập nổi, dấu sáp",
      "Hero poster tạp chí",
      "Album lưới tạp chí",
      "Đếm ngày trên lịch cổ điển",
      "Vé mừng cưới lật mã QR",
      "Lời chúc trong phong bì"
    ],
    "editor": {
      "sections": {
        "couple": "top",
        "cover": "top",
        "letter": "#letter",
        "album": "#album",
        "event": "#info",
        "places": "#info",
        "countdown": "#countdown",
        "story": null,
        "gift": "#gift",
        "thanks": "footer.thanks",
        "settings": "top"
      },
      "max": {
        "countdown": 4
      }
    },
    "data": {
      "schemaVersion": 2,
      "theme": "thu",
      "site": {
        "title": "{groom} & {bride} - Wedding Invitation",
        "description": "Thiệp mời cưới {groom} & {bride} — {dateHuman}."
      },
      "couple": {
        "groom": {
          "name": "Hoàng Long",
          "parents": {
            "father": "Vũ Minh Tuấn",
            "mother": "Hoàng Thị Lan"
          },
          "address": [
            "Số 12 Phan Đình Phùng,",
            "Quận Ba Đình, Hà Nội"
          ]
        },
        "bride": {
          "name": "Bảo Anh",
          "parents": {
            "father": "Đặng Văn Khoa",
            "mother": "Trịnh Thị Nga"
          },
          "address": [
            "Số 31 Hàng Bông,",
            "Quận Hoàn Kiếm, Hà Nội"
          ]
        }
      },
      "event": {
        "date": "2027-10-16",
        "time": "10:30",
        "countdownTime": "09:00",
        "lunarDate": "(Tức ngày 17/09 năm Đinh Mùi)",
        "venue": "Trung tâm hội nghị Cốm Vòng",
        "city": null,
        "schedule": [
          {
            "label": "Đón khách",
            "time": "08:30"
          },
          {
            "label": "Lễ thành hôn",
            "time": "09:00"
          },
          {
            "label": "Khai tiệc",
            "time": "10:30"
          }
        ],
        "ceremonies": {
          "groom": null,
          "bride": null
        }
      },
      "locations": [
        {
          "side": "groom",
          "label": "Trung tâm hội nghị Cốm Vòng",
          "address": "Số 2 Trần Quang Khải, Hoàn Kiếm, Hà Nội",
          "mapUrl": ""
        }
      ],
      "stories": {
        "groom": {
          "role": "Trưởng Nam",
          "text": "Mùa thu năm ấy anh gặp em, và chọn em cho mọi mùa sau.",
          "image": "./assets/img/story-groom.jpg",
          "imageAlt": "Chú rể Hoàng Long"
        },
        "bride": {
          "role": "Út Nữ",
          "text": "Em thương anh, như lá vàng thương gió thu.",
          "image": "./assets/img/story-bride.jpg",
          "imageAlt": "Cô dâu Bảo Anh"
        }
      },
      "timeline": [],
      "images": {
        "envelope": null,
        "heroSlides": [
          {
            "src": "./assets/img/gallery-image11.jpg",
            "alt": "Ảnh cưới 1"
          },
          {
            "src": "./assets/img/gallery-image8.jpg",
            "alt": "Ảnh cưới 2"
          },
          {
            "src": "./assets/img/gallery-image15.jpg",
            "alt": "Ảnh cưới 3"
          },
          {
            "src": "./assets/img/hero-hero3.jpg",
            "alt": "Ảnh cưới 4"
          }
        ],
        "introduction": "./assets/img/gallery-image9.jpg",
        "gallery": [
          "./assets/img/gallery-image1.jpg",
          "./assets/img/gallery-image2.jpg",
          "./assets/img/gallery-image3.jpg",
          "./assets/img/gallery-image4.jpg",
          "./assets/img/gallery-image5.jpg",
          "./assets/img/gallery-image6.jpg",
          "./assets/img/gallery-image7.jpg",
          "./assets/img/gallery-image8.jpg",
          "./assets/img/gallery-image9.jpg",
          "./assets/img/gallery-image10.jpg",
          "./assets/img/gallery-image11.jpg",
          "./assets/img/gallery-image12.jpg",
          "./assets/img/gallery-image13.jpg",
          "./assets/img/gallery-image14.jpg",
          "./assets/img/gallery-image15.jpg",
          "./assets/img/gallery-image16.jpg"
        ],
        "countdownMain": {
          "src": "./assets/img/gallery-image9.jpg",
          "alt": "Ảnh cưới"
        },
        "countdown": [
          "./assets/img/gallery-image2.jpg",
          "./assets/img/gallery-image3.jpg",
          "./assets/img/gallery-image4.jpg",
          "./assets/img/gallery-image5.jpg"
        ],
        "calendar": null,
        "thanks": "./assets/img/hero-hero3.jpg"
      },
      "gift": {
        "groom": {
          "holder": "VU HOANG LONG",
          "bank": "BIDV",
          "accountNumber": "12510000987654",
          "qr": "./assets/img/qr-groom.png"
        },
        "bride": {
          "holder": "DANG BAO ANH",
          "bank": "VPBank",
          "accountNumber": "190288776655",
          "qr": "./assets/img/qr-bride.png"
        }
      },
      "music": {
        "audio": "./assets/music/vaycuoi.mp3",
        "icon": null
      },
      "rsvp": {
        "endpoint": ""
      }
    }
  },
  {
    "id": "wek-dong",
    "name": "Đông · Mai Trắng",
    "tagline": "Tím mận dập nổi sang trọng, mai trắng và tuyết",
    "description": "Bộ thiệp mùa đông trên phong bì tím mận dập nổi hoa, dấu sáp ngà, tuyết rơi nhẹ. Cùng bố cục bộ Bốn mùa.",
    "tags": [
      "Bốn mùa",
      "Sang trọng"
    ],
    "colors": [
      "#5a3343",
      "#ede0e5",
      "#f8f9fc"
    ],
    "price": 399000,
    "views": 1764,
    "url": "invitations/wek-dong/index.html",
    "poster": "invitations/wek-dong/assets/img/image14.jpg",
    "preview": {
      "openSelector": "#gate-seal",
      "openDelay": 3200
    },
    "features": [
      "Cổng phong bì dập nổi, dấu sáp",
      "Hero poster tạp chí",
      "Album lưới tạp chí",
      "Đếm ngày trên lịch cổ điển",
      "Vé mừng cưới lật mã QR",
      "Lời chúc trong phong bì"
    ],
    "editor": {
      "sections": {
        "couple": "top",
        "cover": "top",
        "letter": "#letter",
        "album": "#album",
        "event": "#info",
        "places": "#info",
        "countdown": "#countdown",
        "story": null,
        "gift": "#gift",
        "thanks": "footer.thanks",
        "settings": "top"
      },
      "max": {
        "countdown": 4
      }
    },
    "data": {
      "schemaVersion": 2,
      "theme": "dong",
      "site": {
        "title": "{groom} & {bride} - Wedding Invitation",
        "description": "Thiệp mời cưới {groom} & {bride} — {dateHuman}."
      },
      "couple": {
        "groom": {
          "name": "Gia Huy",
          "parents": {
            "father": "Bùi Thanh Sơn",
            "mother": "Lý Thị Hoa"
          },
          "address": [
            "Số 7 Trần Hưng Đạo,",
            "Phường 1, Đà Lạt"
          ]
        },
        "bride": {
          "name": "Khánh Linh",
          "parents": {
            "father": "Phan Văn Nam",
            "mother": "Võ Thị Yến"
          },
          "address": [
            "Số 15 Hùng Vương,",
            "Phường 9, Đà Lạt"
          ]
        }
      },
      "event": {
        "date": "2027-01-09",
        "time": "10:30",
        "countdownTime": "09:00",
        "lunarDate": "(Tức ngày 02/12 năm Bính Ngọ)",
        "venue": "Khách sạn Đồi Thông",
        "city": null,
        "schedule": [
          {
            "label": "Đón khách",
            "time": "08:30"
          },
          {
            "label": "Lễ thành hôn",
            "time": "09:00"
          },
          {
            "label": "Khai tiệc",
            "time": "10:30"
          }
        ],
        "ceremonies": {
          "groom": null,
          "bride": null
        }
      },
      "locations": [
        {
          "side": "groom",
          "label": "Khách sạn Đồi Thông",
          "address": "Số 1 Phù Đổng Thiên Vương, Đà Lạt, Lâm Đồng",
          "mapUrl": ""
        }
      ],
      "stories": {
        "groom": {
          "role": "Trưởng Nam",
          "text": "Mùa đông bên em chẳng bao giờ lạnh.",
          "image": "./assets/img/image18.jpg",
          "imageAlt": "Chú rể Gia Huy"
        },
        "bride": {
          "role": "Út Nữ",
          "text": "Anh là hơi ấm em muốn giữ suốt đời.",
          "image": "./assets/img/image19.jpg",
          "imageAlt": "Cô dâu Khánh Linh"
        }
      },
      "timeline": [],
      "images": {
        "envelope": null,
        "heroSlides": [
          {
            "src": "./assets/img/image14.jpg",
            "alt": "Ảnh cưới 1"
          },
          {
            "src": "./assets/img/image13.jpg",
            "alt": "Ảnh cưới 2"
          },
          {
            "src": "./assets/img/image20.jpg",
            "alt": "Ảnh cưới 3"
          },
          {
            "src": "./assets/img/couple-intro.jpg",
            "alt": "Ảnh cưới 4"
          }
        ],
        "introduction": "./assets/img/image21.jpg",
        "gallery": [
          "./assets/img/image14.jpg",
          "./assets/img/image13.jpg",
          "./assets/img/image20.jpg",
          "./assets/img/image21.jpg",
          "./assets/img/image6.jpg",
          "./assets/img/image8.jpg",
          "./assets/img/image23-portrait.jpg",
          "./assets/img/image2.jpg",
          "./assets/img/image18.jpg",
          "./assets/img/image19.jpg",
          "./assets/img/thanks.jpg",
          "./assets/img/couple-intro.jpg"
        ],
        "countdownMain": {
          "src": "./assets/img/image21.jpg",
          "alt": "Ảnh cưới"
        },
        "countdown": [
          "./assets/img/image6.jpg",
          "./assets/img/image8.jpg",
          "./assets/img/image1.jpg",
          "./assets/img/image23-portrait.jpg"
        ],
        "calendar": null,
        "thanks": "./assets/img/couple-intro.jpg"
      },
      "gift": {
        "groom": {
          "holder": "BUI GIA HUY",
          "bank": "Agribank",
          "accountNumber": "5300205123456",
          "qr": "./assets/img/qr-groom.png"
        },
        "bride": {
          "holder": "PHAN KHANH LINH",
          "bank": "Sacombank",
          "accountNumber": "060123456789",
          "qr": "./assets/img/qr-bride.png"
        }
      },
      "music": {
        "audio": "./assets/music/vaycuoi.mp3",
        "icon": null
      },
      "rsvp": {
        "endpoint": ""
      }
    }
  },
  {
    "id": "wed-rose",
    "name": "Rose Bordeaux",
    "tagline": "Đỏ rượu vang, phong bì giấy thủ công và dấu sáp hoa hồng",
    "description": "Thiệp tông đỏ rượu vang cổ điển. Phong bì giấy thủ công cùng màu, dấu sáp hoa hồng; mở phong bì thì lá thư rút ra và bay vòng như sao chổi rồi đập vào phong bì để lộ thiệp.",
    "tags": [
      "Cổ điển",
      "Sang trọng"
    ],
    "colors": [
      "#4e0707",
      "#c9a227",
      "#fbf6ec"
    ],
    "price": 499000,
    "views": 4210,
    "badge": "Cao cấp",
    "url": "invitations/wed-rose/index.html",
    "poster": "invitations/wed-rose/assets/img/hero1.jpg",
    "preview": {
      "openSelector": "#envelope",
      "openDelay": 5600
    },
    "features": [
      "Phong bì giấy thủ công, dấu sáp hồng",
      "Lá thư bay kiểu sao chổi",
      "Cánh hoa hồng rơi",
      "Album ảnh",
      "Mừng cưới QR",
      "Gửi lời chúc"
    ],
    "editor": {
      "sections": {
        "couple": "section.invite@0",
        "cover": "top",
        "letter": "section@1",
        "album": "section@2",
        "event": "section.invite@0",
        "places": ".wishes-map-section",
        "countdown": "section@4",
        "story": null,
        "gift": null,
        "thanks": null,
        "settings": "top"
      },
      "max": {
        "cover": 2,
        "countdown": 4
      },
      "hide": [
        "couple.address"
      ]
    },
    "data": {
      "schemaVersion": 2,
      "theme": null,
      "site": {
        "title": "Thiệp Cưới — {groom} & {bride} | {dateCompact}",
        "description": "{groom} & {bride} — {dateHuman}, {venue}, {city}."
      },
      "couple": {
        "groom": {
          "name": "Hoàng Vinh",
          "parents": {
            "father": "Nguyễn Văn Hùng",
            "mother": "Trần Thị Lan"
          },
          "address": [
            "Số 96 Nguyễn Vân Bình,",
            "Yên Bắc Duy Tiên Hà Nam"
          ]
        },
        "bride": {
          "name": "Nguyễn Nhung",
          "parents": {
            "father": "Nguyễn Văn Hùng",
            "mother": "Trần Thị Lan"
          },
          "address": [
            "Số 96 Nguyễn Vân Bình,",
            "Yên Bắc Duy Tiên Hà Nam"
          ]
        }
      },
      "event": {
        "date": "2026-12-25",
        "time": "10:30",
        "countdownTime": "09:00",
        "lunarDate": "(Tức ngày 15/9 Bính Ngọ)",
        "venue": "GEM Center",
        "city": "Hà Nam",
        "schedule": [
          {
            "label": "Đón khách",
            "time": "17:00"
          },
          {
            "label": "Khai tiệc",
            "time": "18:30"
          }
        ],
        "ceremonies": {
          "groom": null,
          "bride": null
        }
      },
      "locations": [
        {
          "side": "groom",
          "label": "Chú rể",
          "address": "Số 96 Nguyễn Vân Bình, Yên Bắc, Duy Tiên, Hà Nam",
          "mapUrl": ""
        },
        {
          "side": "bride",
          "label": "Cô dâu",
          "address": "Số 96 Nguyễn Vân Bình, Yên Bắc, Duy Tiên, Hà Nam",
          "mapUrl": ""
        }
      ],
      "stories": {
        "groom": {
          "role": "Chú rể",
          "text": "Gặp em, mọi con đường anh đi đều có điểm đến.",
          "image": "./assets/img/groom.jpg",
          "imageAlt": "Chú rể Hoàng Vinh"
        },
        "bride": {
          "role": "Cô dâu",
          "text": "Anh là bình yên của em, hôm nay và mãi mãi.",
          "image": "./assets/img/bride.jpg",
          "imageAlt": "Cô dâu Nguyễn Nhung"
        }
      },
      "timeline": [
        {
          "year": "2021",
          "title": "Gặp nhau",
          "text": "Một chiều thu Hà Nội, quán cà phê nhỏ trên phố Nguyễn Hữu Huân, và một cuốn sách để quên.",
          "image": "./assets/img/image2.jpg"
        },
        {
          "year": "2023",
          "title": "Cùng đi xa",
          "text": "Chuyến Đà Lạt đầu tiên, chiếc xe máy cũ và một cơn mưa bất chợt. Từ hôm đó mọi kế hoạch đều có hai người.",
          "image": "./assets/img/image3.jpg"
        },
        {
          "year": "2024",
          "title": "Lời cầu hôn",
          "text": "Dưới ánh đèn thành phố, một câu hỏi giản dị và một cái gật đầu đầy nước mắt.",
          "image": "./assets/img/image4.jpg"
        },
        {
          "year": "2026",
          "title": "Về chung một nhà",
          "text": "Và rất mong có bạn ở đó, cùng chứng kiến khoảnh khắc này.",
          "image": "./assets/img/image5.jpg"
        }
      ],
      "images": {
        "envelope": "./assets/icon/couple.png",
        "heroSlides": [
          {
            "src": "./assets/img/hero1.jpg",
            "alt": "Ảnh cưới 1"
          },
          {
            "src": "./assets/img/hero2.jpg",
            "alt": "Ảnh cưới 2"
          },
          {
            "src": "./assets/img/hero3.jpg",
            "alt": "Ảnh cưới 3"
          },
          {
            "src": "./assets/img/hero4.jpg",
            "alt": "Ảnh cưới 4"
          }
        ],
        "introduction": "./assets/img/image1.jpg",
        "gallery": [
          "./assets/img/image2.jpg",
          "./assets/img/image3.jpg",
          "./assets/img/image4.jpg",
          "./assets/img/image5.jpg",
          "./assets/img/image6.jpg",
          "./assets/img/image7.jpg",
          "./assets/img/image8.jpg",
          "./assets/img/image9.jpg",
          "./assets/img/image10.jpg",
          "./assets/img/image11.jpg"
        ],
        "countdownMain": {
          "src": "",
          "alt": ""
        },
        "countdown": [
          "./assets/img/hero1.jpg",
          "./assets/img/hero2.jpg",
          "./assets/img/hero3.jpg",
          "./assets/img/hero4.jpg"
        ],
        "calendar": "./assets/img/hero3.jpg",
        "thanks": null
      },
      "gift": {
        "groom": null,
        "bride": null
      },
      "music": {
        "audio": "./assets/sound/vaycuoi.mp3",
        "icon": "./assets/icon/music-note.png"
      },
      "rsvp": {
        "endpoint": null
      }
    }
  },
  {
    "id": "wek-1",
    "name": "Ivory Leaf",
    "tagline": "Trắng ngà và vàng đồng, phong bì giấy thủ công",
    "description": "Thiệp tối giản tông trắng ngà và vàng đồng. Phong bì giấy thủ công vàng đồng có cành hồng vẽ nét trắng, dấu sáp hoa hồng; lá thư bay kiểu sao chổi khi mở thiệp.",
    "tags": [
      "Tối giản",
      "Cổ điển"
    ],
    "colors": [
      "#a98c63",
      "#f6f1e7",
      "#5e4314"
    ],
    "price": 299000,
    "views": 2890,
    "url": "invitations/wek-1/index.html",
    "poster": "invitations/wek-1/assets/img/hero1.jpg",
    "preview": {
      "openSelector": "#open-invitation",
      "openDelay": 5400
    },
    "features": [
      "Phong bì vàng đồng, dấu sáp hồng",
      "Lá thư bay kiểu sao chổi",
      "Thư tỏ tình",
      "Album ảnh",
      "Mừng cưới QR",
      "Gửi lời chúc"
    ],
    "editor": {
      "sections": {
        "couple": "[data-family=\"groom-father\"]",
        "cover": "top",
        "letter": ".love-section",
        "album": ".moments-section",
        "event": ".info-section",
        "places": ".info-section",
        "countdown": ".countdown-section",
        "story": null,
        "gift": ".gift-section",
        "thanks": null,
        "settings": "top"
      },
      "max": {
        "cover": 3,
        "countdown": 4
      },
      "hide": [
        "couple.address",
        "places.label"
      ]
    },
    "data": {
      "schemaVersion": 2,
      "theme": null,
      "site": {
        "title": "Phùng Vinh - Phương Nhung",
        "description": ""
      },
      "couple": {
        "groom": {
          "name": "Phùng Vinh",
          "parents": {
            "father": "Ông Phùng Văn Thiết",
            "mother": "Bà Hoàng Thị Thuý"
          },
          "address": []
        },
        "bride": {
          "name": "Phương Nhung",
          "parents": {
            "father": "Ông Nguyễn Đức Châu",
            "mother": "Bà Nguyễn Thị Lan"
          },
          "address": []
        }
      },
      "event": {
        "date": null,
        "time": null,
        "countdownTime": null,
        "lunarDate": null,
        "venue": null,
        "city": null,
        "schedule": [],
        "ceremonies": {
          "groom": {
            "date": "2026-11-25",
            "time": "16:30",
            "arrival": "16:00",
            "ceremony": "16:30",
            "banquet": "16:30"
          },
          "bride": {
            "date": "2026-11-24",
            "time": "09:30",
            "arrival": "09:00",
            "ceremony": "09:30",
            "banquet": "12:00"
          }
        }
      },
      "locations": [
        {
          "side": "groom",
          "label": "Nhà trai",
          "address": "Tại Nhà riêng - Xóm Cổ Phương, xã Trùng Khánh, Tỉnh Cao Bằng",
          "mapUrl": "https://www.google.com/maps/place/22%C2%B047'06.9%22N+106%C2%B030'33.3%22E/@22.7857062,106.508718,17.75z/data=!4m4!3m3!8m2!3d22.785245!4d106.509246?entry=ttu&g_ep=EgoyMDI2MTAyOC4wIKXMDSoASAFQAw%3D%3D"
        },
        {
          "side": "bride",
          "label": "Nhà gái",
          "address": "Đình Quan Nha Tổ dân phố Quan Nha- phường Duy Tiên- tỉnh Ninh Bình",
          "mapUrl": "https://www.google.com/maps/search/?api=1&query=20.63713836669922,105.98127746582031"
        }
      ],
      "stories": {
        "groom": {
          "role": "Chú rể",
          "text": "Anh từng nghĩ hạnh phúc còn xa lắm. Cho đến ngày gặp em.",
          "image": "./assets/img/gallery-optimized/image8.jpg",
          "imageAlt": "Chú rể Hoàng Vinh"
        },
        "bride": {
          "role": "Cô dâu",
          "text": "Chỉ cần một người nắm tay em mỗi sáng thức dậy. Và người ấy, hóa ra, chính là anh.",
          "image": "./assets/img/gallery-optimized/image10.jpg",
          "imageAlt": "Cô dâu Nguyễn Nhung"
        }
      },
      "timeline": [],
      "images": {
        "envelope": null,
        "heroSlides": [
          {
            "src": "./assets/img/hero-optimized/hero1.jpg",
            "alt": "Ảnh cưới 1"
          },
          {
            "src": "./assets/img/hero-optimized/hero2.jpg",
            "alt": "Ảnh cưới 2"
          },
          {
            "src": "./assets/img/hero-optimized/hero3.jpg",
            "alt": "Ảnh cưới 3"
          }
        ],
        "introduction": null,
        "gallery": [
          "./assets/img/gallery-optimized/image1.jpg",
          "./assets/img/gallery-optimized/image2.jpg",
          "./assets/img/gallery-optimized/image3.jpg",
          "./assets/img/gallery-optimized/image4.jpg",
          "./assets/img/gallery-optimized/image5.jpg",
          "./assets/img/gallery-optimized/image6.jpg",
          "./assets/img/gallery-optimized/image7.jpg"
        ],
        "countdownMain": {
          "src": "./assets/img/image18.jpg",
          "alt": "Ảnh cưới"
        },
        "countdown": [
          "./assets/img/hero-optimized/hero1.jpg",
          "./assets/img/hero-optimized/hero2.jpg",
          "./assets/img/hero-optimized/hero3.jpg",
          "./assets/img/hero-optimized/hero4.jpg"
        ],
        "calendar": null,
        "thanks": null
      },
      "gift": {
        "groom": {
          "holder": "PHUNG VAN VINH",
          "bank": "VIB",
          "accountNumber": "044871214",
          "qr": "./assets/img/groom-qr.jpg"
        },
        "bride": {
          "holder": "NGUYEN THI NHUNG",
          "bank": "BIDV",
          "accountNumber": "1280750882",
          "qr": "./assets/img/bride-qr.jpg"
        }
      },
      "music": {
        "audio": "./assets/sound/vaycuoi.mp3",
        "icon": null
      },
      "rsvp": {
        "endpoint": "https://script.google.com/macros/s/AKfycbxojB-5_Pcyp8hBP5q0hm64PLmEYidO4nokolSOIzcuagisBGbb2Dv4qsi7zhujJOo/exec"
      }
    }
  },
  {
    "id": "wek-2",
    "name": "Starlight",
    "tagline": "Xanh đêm, phong bì nhung và sao rơi",
    "description": "Thiệp xanh đêm với sao rơi lấp lánh. Cổng là phong bì nhung xanh hoa dập nổi nhẹ, dấu sáp vàng; chạm dấu sáp, 4 cánh phong bì từ từ mở ra.",
    "tags": [
      "Hiện đại",
      "Sang trọng"
    ],
    "colors": [
      "#26245e",
      "#d8b26a",
      "#f7f3ea"
    ],
    "price": 449000,
    "views": 2275,
    "url": "invitations/wek-2/index.html",
    "poster": "invitations/wek-2/assets/img/hero-optimized/hero1.jpg",
    "preview": {
      "openSelector": "#op-open",
      "openDelay": 3600
    },
    "features": [
      "Cổng phong bì nhung, dấu sáp vàng",
      "Sao rơi lấp lánh",
      "Album ảnh",
      "Mừng cưới QR",
      "Gửi lời chúc"
    ],
    "editor": {
      "sections": {
        "couple": ".introduce",
        "cover": "top",
        "letter": ".introduce",
        "album": "#album",
        "event": "#journey",
        "places": "#journey",
        "countdown": "#countdown",
        "story": null,
        "gift": "#gift",
        "thanks": null,
        "settings": "top"
      },
      "dateFrom": "ceremonies",
      "max": {
        "cover": 3,
        "countdown": 4
      },
      "hide": [
        "couple.address"
      ]
    },
    "data": {
      "schemaVersion": 2,
      "theme": null,
      "site": {
        "title": "Phùng Vinh - Hồng Nhung",
        "description": "Thiệp mời chung vui ngày cưới của chúng mình."
      },
      "couple": {
        "groom": {
          "name": "Phùng Vinh",
          "parents": {
            "father": "Ông Phùng Văn Thiết",
            "mother": "Bà Hoàng Thị Thuý"
          },
          "address": []
        },
        "bride": {
          "name": "Phương Nhung",
          "parents": {
            "father": "Ông Nguyễn Đức Châu",
            "mother": "Bà Nguyễn Thị Lan"
          },
          "address": []
        }
      },
      "event": {
        "date": null,
        "time": null,
        "countdownTime": null,
        "lunarDate": null,
        "venue": null,
        "city": null,
        "schedule": [],
        "ceremonies": {
          "groom": {
            "date": "2026-12-25",
            "time": "16:30",
            "arrival": "16:00",
            "ceremony": "16:30",
            "banquet": "16:30"
          },
          "bride": {
            "date": "2026-12-24",
            "time": "09:30",
            "arrival": "09:00",
            "ceremony": "09:30",
            "banquet": "12:00"
          }
        }
      },
      "locations": [
        {
          "side": "groom",
          "label": "Nhà trai",
          "address": "Tại Nhà riêng - Xóm Cổ Phương, xã Trùng Khánh, Tỉnh Cao Bằng",
          "mapUrl": "https://www.google.com/maps/place/22%C2%B047'06.9%22N+106%C2%B030'33.3%22E/@22.7857062,106.508718,17.75z/data=!4m4!3m3!8m2!3d22.785245!4d106.509246?entry=ttu&g_ep=EgoyMDI2MTAyOC4wIKXMDSoASAFQAw%3D%3D"
        },
        {
          "side": "bride",
          "label": "Nhà gái",
          "address": "Đình Quan Nha Tổ dân phố Quan Nha- phường Duy Tiên- tỉnh Ninh Bình",
          "mapUrl": "https://www.google.com/maps/search/?api=1&query=20.63713836669922,105.98127746582031"
        }
      ],
      "stories": {
        "groom": {
          "role": "Chú rể",
          "text": "Anh từng nghĩ hạnh phúc còn xa lắm. Cho đến ngày gặp em.",
          "image": "./assets/img/hero-optimized/hero1.jpg",
          "imageAlt": "Chú rể Phùng Vinh"
        },
        "bride": {
          "role": "Cô dâu",
          "text": "Chỉ cần một người nắm tay em mỗi sáng thức dậy. Và người ấy, hóa ra, chính là anh.",
          "image": "./assets/img/hero-optimized/hero3.jpg",
          "imageAlt": "Cô dâu Phương Nhung"
        }
      },
      "timeline": [],
      "images": {
        "envelope": null,
        "heroSlides": [
          {
            "src": "./assets/img/hero-optimized/hero1.jpg",
            "alt": "Ảnh cưới 1"
          },
          {
            "src": "./assets/img/hero-optimized/hero2.jpg",
            "alt": "Ảnh cưới 2"
          },
          {
            "src": "./assets/img/hero-optimized/hero3.jpg",
            "alt": "Ảnh cưới 3"
          }
        ],
        "introduction": "./assets/img/hero-optimized/hero2.jpg",
        "gallery": [
          "./assets/img/gallery-optimized/image1.jpg",
          "./assets/img/gallery-optimized/image2.jpg",
          "./assets/img/gallery-optimized/image3.jpg",
          "./assets/img/gallery-optimized/image4.jpg",
          "./assets/img/gallery-optimized/image5.jpg",
          "./assets/img/gallery-optimized/image6.jpg",
          "./assets/img/gallery-optimized/image7.jpg",
          "./assets/img/gallery-optimized/image8.jpg",
          "./assets/img/gallery-optimized/image9.jpg",
          "./assets/img/gallery-optimized/image10.jpg",
          "./assets/img/gallery-optimized/image11.jpg",
          "./assets/img/gallery-optimized/image12.jpg",
          "./assets/img/gallery-optimized/image13.jpg",
          "./assets/img/gallery-optimized/image14.jpg",
          "./assets/img/gallery-optimized/image15.jpg",
          "./assets/img/gallery-optimized/image16.jpg"
        ],
        "countdownMain": {
          "src": "./assets/img/gallery-optimized/image7.jpg",
          "alt": "Ảnh cưới"
        },
        "countdown": [
          "./assets/img/hero-optimized/hero1.jpg",
          "./assets/img/hero-optimized/hero2.jpg",
          "./assets/img/hero-optimized/hero3.jpg",
          "./assets/img/hero-optimized/hero4.jpg"
        ],
        "calendar": null,
        "thanks": null
      },
      "gift": {
        "groom": {
          "holder": "PHUNG VAN VINH",
          "bank": "VIB",
          "accountNumber": "044871214",
          "qr": "./assets/img/groom-qr.jpg"
        },
        "bride": {
          "holder": "NGUYEN THI NHUNG",
          "bank": "BIDV",
          "accountNumber": "1280750882",
          "qr": "./assets/img/bride-qr.jpg"
        }
      },
      "music": {
        "audio": "./assets/sound/vaycuoi.mp3",
        "icon": null
      },
      "rsvp": {
        "endpoint": "https://script.google.com/macros/s/AKfycbxojB-5_Pcyp8hBP5q0hm64PLmEYidO4nokolSOIzcuagisBGbb2Dv4qsi7zhujJOo/exec"
      }
    }
  },
  {
    "id": "wek-hs1",
    "name": "Daisy Garden",
    "tagline": "Đỏ rượu và cúc hoạ mi, chữ cọ khô",
    "description": "Thiệp cúc hoạ mi tươi tắn, chữ viết cọ khô và hoa cúc rơi. Cổng là phong bì đỏ rượu hoa lan dập nổi nhẹ, dấu sáp vàng hoa lan.",
    "tags": [
      "Pastel",
      "Tối giản"
    ],
    "colors": [
      "#661624",
      "#f3ecdf",
      "#ffffff"
    ],
    "price": 349000,
    "views": 3540,
    "url": "invitations/wek-hs1/index.html",
    "poster": "invitations/wek-hs1/assets/img/image17.jpg",
    "preview": {
      "openSelector": "#gate-seal",
      "openDelay": 3000
    },
    "features": [
      "Cổng phong bì đỏ rượu, dấu sáp vàng",
      "Cúc hoạ mi rơi",
      "Album ảnh",
      "Mừng cưới QR",
      "Gửi lời chúc"
    ],
    "editor": {
      "sections": {
        "couple": "#info",
        "cover": "top",
        "letter": "#letter",
        "album": "#reel",
        "event": "#info",
        "places": "#venue-name",
        "countdown": ".countdown",
        "story": null,
        "gift": ".gift",
        "thanks": "#thanks-text",
        "settings": "top"
      },
      "max": {
        "countdown": 4
      }
    },
    "data": {
      "schemaVersion": 2,
      "theme": null,
      "site": {
        "title": "{groom} & {bride} - Wedding Invitation",
        "description": "Thiệp mời cưới {groom} & {bride} — {dateHuman}."
      },
      "couple": {
        "groom": {
          "name": "Hoàng Nam",
          "parents": {
            "father": "Nguyễn Văn Hùng",
            "mother": "Trần Thị Lan"
          },
          "address": [
            "Số 96 Nguyễn Vân Bình,",
            "Yên Bắc Duy Tiên Hà Nam"
          ]
        },
        "bride": {
          "name": "Nguyễn Hoài",
          "parents": {
            "father": "Lê Văn Bình",
            "mother": "Phạm Thị Mai"
          },
          "address": [
            "Số 213 Nguyễn Hữu Tiến,",
            "Đồng Văn Duy Tiên Hà Nam"
          ]
        }
      },
      "event": {
        "date": "2026-12-19",
        "time": "10:30",
        "countdownTime": "09:00",
        "lunarDate": "(Tức ngày 19/11 Bính Ngọ)",
        "venue": "Tư gia họ nhà trai",
        "city": null,
        "schedule": [
          {
            "label": "Lễ thành hôn",
            "time": "09:00"
          },
          {
            "label": "Đón khách",
            "time": "17:00"
          },
          {
            "label": "Khai tiệc",
            "time": "18:30"
          }
        ],
        "ceremonies": {
          "groom": null,
          "bride": null
        }
      },
      "locations": [
        {
          "side": "groom",
          "label": "Tư gia họ nhà trai",
          "address": "Số 213 Nguyễn Hữu Tiến, Đồng Văn Duy Tiên Hà Nam",
          "mapUrl": ""
        }
      ],
      "stories": {
        "groom": {
          "role": "Trưởng Nam",
          "text": "Tình yêu không chỉ là lời nói, mà là cách chúng ta cùng bước đi qua những năm tháng.",
          "image": "./assets/img/image2.jpg",
          "imageAlt": "Chú rể Hoàng Nam"
        },
        "bride": {
          "role": "Út Nữ",
          "text": "Em chọn cùng anh viết tiếp chương hạnh phúc nhất đời mình.",
          "image": "./assets/img/image3.jpg",
          "imageAlt": "Cô dâu"
        }
      },
      "timeline": [],
      "images": {
        "envelope": null,
        "heroSlides": [
          {
            "src": "./assets/img/image17.jpg",
            "alt": "Ảnh cưới 1"
          },
          {
            "src": "./assets/img/image12.jpg",
            "alt": "Ảnh cưới 2"
          },
          {
            "src": "./assets/img/image21.jpg",
            "alt": "Ảnh cưới 3"
          },
          {
            "src": "./assets/img/thanks.jpg",
            "alt": "Ảnh cưới 4"
          }
        ],
        "introduction": "./assets/img/couple-intro.jpg",
        "gallery": [
          "./assets/img/image4.jpg",
          "./assets/img/image5.jpg",
          "./assets/img/image6.jpg",
          "./assets/img/image7.jpg",
          "./assets/img/image8.jpg",
          "./assets/img/image9.jpg",
          "./assets/img/image10.jpg",
          "./assets/img/image11.jpg",
          "./assets/img/image12.jpg",
          "./assets/img/image13.jpg",
          "./assets/img/image16-portrait.jpg",
          "./assets/img/image23-portrait.jpg",
          "./assets/img/image14.jpg",
          "./assets/img/image15-portrait.jpg",
          "./assets/img/image24-portrait.jpg"
        ],
        "countdownMain": {
          "src": "./assets/img/image10.jpg",
          "alt": "Ảnh cưới"
        },
        "countdown": [
          "./assets/img/image4.jpg",
          "./assets/img/image6.jpg",
          "./assets/img/image8.jpg",
          "./assets/img/image5.jpg"
        ],
        "calendar": null,
        "thanks": "./assets/img/thanks.jpg"
      },
      "gift": {
        "groom": {
          "holder": "",
          "bank": "",
          "accountNumber": "1234567890",
          "qr": ""
        },
        "bride": null
      },
      "music": {
        "audio": "./assets/music/vaycuoi.mp3",
        "icon": null
      },
      "rsvp": {
        "endpoint": ""
      }
    }
  }
] $catalog$::jsonb)
 LOOP
    INSERT INTO templates(code,name,description,thumbnail_url,base_price,tagline,tags,colors,features,badge,view_count)
    VALUES(item->>'id',item->>'name',item->>'description',item->>'poster',(item->>'price')::numeric,
        item->>'tagline',ARRAY(SELECT jsonb_array_elements_text(item->'tags')),
        ARRAY(SELECT jsonb_array_elements_text(item->'colors')),ARRAY(SELECT jsonb_array_elements_text(item->'features')),
        item->>'badge',(item->>'views')::bigint)
    ON CONFLICT(code) WHERE NOT deleted_flag DO NOTHING RETURNING id INTO tid;
    CONTINUE WHEN tid IS NULL;
    prefix := regexp_replace(item->>'url','[^/]+$','');
    INSERT INTO template_versions(template_id,version_no,storage_prefix,public_base_url,manifest,default_data,status)
    VALUES(tid,1,prefix,'/'||prefix,jsonb_build_object('preview',item->'preview','editor',item->'editor'),item->'data','READY')
    RETURNING id INTO vid;
    UPDATE templates SET current_version_id=vid,status='ACTIVE' WHERE id=tid;
 END LOOP;
END $seed$;
