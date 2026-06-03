import {createHotContext as __vite__createHotContext} from "/@vite/client";
import.meta.hot = __vite__createHotContext("/src/app/components/Settings.tsx");
import {Fragment, jsxDEV} from "/@id/__x00__figma:react-jsx-dev-runtime";
import*as RefreshRuntime from "/@react-refresh";
const inWebWorker = typeof WorkerGlobalScope !== "undefined" && self instanceof WorkerGlobalScope;
let prevRefreshReg;
let prevRefreshSig;
if (import.meta.hot && !inWebWorker) {
    if (!window.$RefreshReg$) {
        throw new Error("@vitejs/plugin-react can't detect preamble. Something is wrong.");
    }
    prevRefreshReg = window.$RefreshReg$;
    prevRefreshSig = window.$RefreshSig$;
    window.$RefreshReg$ = RefreshRuntime.getRefreshReg("/workspaces/default/code/src/app/components/Settings.tsx");
    window.$RefreshSig$ = RefreshRuntime.createSignatureFunctionForTransform;
}
var _s = $RefreshSig$();
import {FGCmp} from "/@id/fginspector";
import {ArrowLeft, User, Lock, Moon, Bell, Globe, DollarSign, Info, Shield, ChevronRight, LogOut} from "/node_modules/.vite/deps/lucide-react.js?v=0a376217";
import {useNavigate} from "/node_modules/.vite/deps/react-router.js?v=e46da04a";
import {useState} from "/@id/__x00__figma:react-base";
function RadioOption({label, checked, onSelect}) {
    return /* @__PURE__ */
    jsxDEV(FGCmp, {
        _fgT: "button",
        _fgS: "bjgw0",
        _fgB: 1780451178304,
        _fgD: true,
        onClick: onSelect,
        className: "flex items-center gap-3 py-3 w-full hover:bg-surface-variant/50 px-1 rounded-lg transition-colors",
        "data-fg-bjgw0": "2.98:2.17440:/src/app/components/Settings.tsx:14:5:465:546:e:button:ete:1",
        children: [/* @__PURE__ */
        jsxDEV(FGCmp, {
            _fgT: "div",
            _fgS: "bjgw1",
            _fgB: 1780451178304,
            className: "w-5 h-5 rounded-full border-2 flex items-center justify-center flex-shrink-0 transition-colors",
            style: {
                borderColor: checked ? "#8B7FE8" : "var(--md-sys-color-outline)"
            },
            "data-fg-bjgw1": "2.98:2.17440:/src/app/components/Settings.tsx:15:7:609:325:e:div:x",
            children: checked && /* @__PURE__ */
            jsxDEV(FGCmp, {
                _fgT: "div",
                _fgS: "bjgw3",
                _fgB: 1780451178304,
                className: "w-2.5 h-2.5 rounded-full",
                style: {
                    background: "#8B7FE8"
                },
                "data-fg-bjgw3": "2.98:2.17440:/src/app/components/Settings.tsx:19:21:842:78:e:div"
            }, void 0, false, {
                fileName: "/workspaces/default/code/src/app/components/Settings.tsx",
                lineNumber: 39,
                columnNumber: 21
            }, this)
        }, void 0, false, {
            fileName: "/workspaces/default/code/src/app/components/Settings.tsx",
            lineNumber: 35,
            columnNumber: 7
        }, this), /* @__PURE__ */
        jsxDEV(FGCmp, {
            _fgT: "span",
            _fgS: "bjgw4",
            _fgB: 1780451178304,
            className: "text-sm text-on-surface",
            "data-fg-bjgw4": "2.98:2.17440:/src/app/components/Settings.tsx:21:7:941:56:e:span:x",
            children: label
        }, void 0, false, {
            fileName: "/workspaces/default/code/src/app/components/Settings.tsx",
            lineNumber: 41,
            columnNumber: 7
        }, this)]
    }, void 0, true, {
        fileName: "/workspaces/default/code/src/app/components/Settings.tsx",
        lineNumber: 34,
        columnNumber: 5
    }, this);
}
_c = RadioOption;
function PopupModal({title, children, onClose}) {
    return /* @__PURE__ */
    jsxDEV(Fragment, {
        children: /* @__PURE__ */
        jsxDEV(FGCmp, {
            _fgT: "div",
            _fgS: "bjgw7",
            _fgB: 1780451178304,
            className: "fixed inset-0 bg-black/50 z-50 flex items-center justify-center px-6",
            onClick: onClose,
            "data-fg-bjgw7": "2.98:2.17440:/src/app/components/Settings.tsx:29:7:1163:980:e:div:e",
            children: /* @__PURE__ */
            jsxDEV(FGCmp, {
                _fgT: "div",
                _fgS: "bjgw8",
                _fgB: 1780451178304,
                className: "bg-card rounded-3xl p-6 w-full max-w-sm shadow-2xl",
                onClick: (e) => e.stopPropagation(),
                "data-fg-bjgw8": "2.98:2.17440:/src/app/components/Settings.tsx:30:9:1276:854:e:div:etetcte",
                children: [/* @__PURE__ */
                jsxDEV(FGCmp, {
                    _fgT: "div",
                    _fgS: "bjgw9",
                    _fgB: 1780451178304,
                    className: "w-12 h-12 rounded-full flex items-center justify-center mx-auto mb-4",
                    style: {
                        background: "linear-gradient(135deg, #8B7FE8 0%, #4ECDC4 100%)"
                    },
                    "data-fg-bjgw9": "2.98:2.17440:/src/app/components/Settings.tsx:31:11:1392:266:e:div:e",
                    children: /* @__PURE__ */
                    jsxDEV(FGCmp, {
                        _fgT: Info,
                        _fgS: "bjgw10",
                        _fgB: 1780451178304,
                        className: "w-6 h-6 text-white",
                        "data-fg-bjgw10": "2.98:2.17440:/src/app/components/Settings.tsx:35:13:1602:39:e:Info::::::DcjU"
                    }, void 0, false, {
                        fileName: "/workspaces/default/code/src/app/components/Settings.tsx",
                        lineNumber: 55,
                        columnNumber: 13
                    }, this)
                }, void 0, false, {
                    fileName: "/workspaces/default/code/src/app/components/Settings.tsx",
                    lineNumber: 51,
                    columnNumber: 11
                }, this), /* @__PURE__ */
                jsxDEV(FGCmp, {
                    _fgT: "h3",
                    _fgS: "bjgw11",
                    _fgB: 1780451178304,
                    className: "text-lg font-bold text-on-surface text-center mb-4",
                    "data-fg-bjgw11": "2.98:2.17440:/src/app/components/Settings.tsx:37:11:1669:79:e:h3:x",
                    children: title
                }, void 0, false, {
                    fileName: "/workspaces/default/code/src/app/components/Settings.tsx",
                    lineNumber: 57,
                    columnNumber: 11
                }, this), children, /* @__PURE__ */
                jsxDEV(FGCmp, {
                    _fgT: "div",
                    _fgS: "bjgw14",
                    _fgB: 1780451178304,
                    className: "flex justify-end mt-4",
                    "data-fg-bjgw14": "2.98:2.17440:/src/app/components/Settings.tsx:39:11:1780:335:e:div:e",
                    children: /* @__PURE__ */
                    jsxDEV(FGCmp, {
                        _fgT: "button",
                        _fgS: "bjgw15",
                        _fgB: 1780451178304,
                        onClick: onClose,
                        className: "px-6 py-2.5 rounded-full font-medium text-sm text-white",
                        style: {
                            background: "linear-gradient(135deg, #8B7FE8 0%, #4ECDC4 100%)"
                        },
                        "data-fg-bjgw15": "2.98:2.17440:/src/app/components/Settings.tsx:40:13:1832:266:e:button:t",
                        children: "Đóng"
                    }, void 0, false, {
                        fileName: "/workspaces/default/code/src/app/components/Settings.tsx",
                        lineNumber: 60,
                        columnNumber: 13
                    }, this)
                }, void 0, false, {
                    fileName: "/workspaces/default/code/src/app/components/Settings.tsx",
                    lineNumber: 59,
                    columnNumber: 11
                }, this)]
            }, void 0, true, {
                fileName: "/workspaces/default/code/src/app/components/Settings.tsx",
                lineNumber: 50,
                columnNumber: 9
            }, this)
        }, void 0, false, {
            fileName: "/workspaces/default/code/src/app/components/Settings.tsx",
            lineNumber: 49,
            columnNumber: 7
        }, this)
    }, void 0, false, {
        fileName: "/workspaces/default/code/src/app/components/Settings.tsx",
        lineNumber: 48,
        columnNumber: 5
    }, this);
}
_c2 = PopupModal;
export default function Settings({onLogout}) {
    _s();
    const navigate = useNavigate();
    const [popup,setPopup] = useState(null);
    const [notifOn,setNotifOn] = useState(true);
    const [theme,setTheme] = useState("system");
    const [lang,setLang] = useState("vi");
    const [currency,setCurrency] = useState("VND");
    const themeLabel = theme === "system" ? "Theo hệ thống" : theme === "light" ? "Sáng" : "Tối";
    const langLabel = lang === "vi" ? "Tiếng Việt" : "English";
    return /* @__PURE__ */
    jsxDEV(FGCmp, {
        _fgT: "div",
        _fgS: "bjgw17",
        _fgB: 1780451178304,
        _fgD: true,
        className: "min-h-screen bg-background",
        "data-fg-bjgw17": "2.98:2.17440:/src/app/components/Settings.tsx:66:5:2673:7594:e:div:xtetetxtxtxtxtxtx:1",
        children: [/* @__PURE__ */
        jsxDEV(FGCmp, {
            _fgT: "div",
            _fgS: "bjgw19",
            _fgB: 1780451178304,
            className: "text-white px-4 pt-10 pb-16 rounded-b-[32px] relative",
            style: {
                background: "linear-gradient(135deg, #8B7FE8 0%, #4ECDC4 100%)"
            },
            "data-fg-bjgw19": "2.98:2.17440:/src/app/components/Settings.tsx:68:7:2753:1197:e:div:ete",
            children: [/* @__PURE__ */
            jsxDEV(FGCmp, {
                _fgT: "div",
                _fgS: "bjgw20",
                _fgB: 1780451178304,
                className: "flex items-center gap-3 mb-5",
                "data-fg-bjgw20": "2.98:2.17440:/src/app/components/Settings.tsx:72:9:2932:374:e:div:ete",
                children: [/* @__PURE__ */
                jsxDEV(FGCmp, {
                    _fgT: "button",
                    _fgS: "bjgw21",
                    _fgB: 1780451178304,
                    onClick: () => navigate(-1),
                    className: "w-10 h-10 rounded-full bg-white/20 flex items-center justify-center hover:bg-white/30 transition-colors",
                    "data-fg-bjgw21": "2.98:2.17440:/src/app/components/Settings.tsx:73:11:2989:230:e:button:e",
                    children: /* @__PURE__ */
                    jsxDEV(FGCmp, {
                        _fgT: ArrowLeft,
                        _fgS: "bjgw22",
                        _fgB: 1780451178304,
                        className: "w-5 h-5 text-white",
                        "data-fg-bjgw22": "2.98:2.17440:/src/app/components/Settings.tsx:74:13:3155:44:e:ArrowLeft::::::EIC8"
                    }, void 0, false, {
                        fileName: "/workspaces/default/code/src/app/components/Settings.tsx",
                        lineNumber: 94,
                        columnNumber: 13
                    }, this)
                }, void 0, false, {
                    fileName: "/workspaces/default/code/src/app/components/Settings.tsx",
                    lineNumber: 93,
                    columnNumber: 11
                }, this), /* @__PURE__ */
                jsxDEV(FGCmp, {
                    _fgT: "h1",
                    _fgS: "bjgw23",
                    _fgB: 1780451178304,
                    className: "text-lg font-semibold text-white",
                    "data-fg-bjgw23": "2.98:2.17440:/src/app/components/Settings.tsx:76:11:3230:61:e:h1:t",
                    children: "Cài đặt"
                }, void 0, false, {
                    fileName: "/workspaces/default/code/src/app/components/Settings.tsx",
                    lineNumber: 96,
                    columnNumber: 11
                }, this)]
            }, void 0, true, {
                fileName: "/workspaces/default/code/src/app/components/Settings.tsx",
                lineNumber: 92,
                columnNumber: 9
            }, this), /* @__PURE__ */
            jsxDEV(FGCmp, {
                _fgT: "div",
                _fgS: "bjgw25",
                _fgB: 1780451178304,
                className: "flex items-center gap-4",
                "data-fg-bjgw25": "2.98:2.17440:/src/app/components/Settings.tsx:78:9:3315:622:e:div:ete",
                children: [/* @__PURE__ */
                jsxDEV(FGCmp, {
                    _fgT: "div",
                    _fgS: "bjgw26",
                    _fgB: 1780451178304,
                    className: "w-18 h-18 w-16 h-16 rounded-full bg-white/25 border-2 border-white/50 flex items-center justify-center",
                    "data-fg-bjgw26": "2.98:2.17440:/src/app/components/Settings.tsx:79:11:3367:206:e:div:e",
                    children: /* @__PURE__ */
                    jsxDEV(FGCmp, {
                        _fgT: "span",
                        _fgS: "bjgw27",
                        _fgB: 1780451178304,
                        className: "text-2xl font-bold text-white",
                        "data-fg-bjgw27": "2.98:2.17440:/src/app/components/Settings.tsx:80:13:3500:56:e:span:t",
                        children: "T"
                    }, void 0, false, {
                        fileName: "/workspaces/default/code/src/app/components/Settings.tsx",
                        lineNumber: 100,
                        columnNumber: 13
                    }, this)
                }, void 0, false, {
                    fileName: "/workspaces/default/code/src/app/components/Settings.tsx",
                    lineNumber: 99,
                    columnNumber: 11
                }, this), /* @__PURE__ */
                jsxDEV(FGCmp, {
                    _fgT: "div",
                    _fgS: "bjgw29",
                    _fgB: 1780451178304,
                    "data-fg-bjgw29": "2.98:2.17440:/src/app/components/Settings.tsx:82:11:3584:338:e:div:etete",
                    children: [/* @__PURE__ */
                    jsxDEV(FGCmp, {
                        _fgT: "p",
                        _fgS: "bjgw30",
                        _fgB: 1780451178304,
                        className: "text-lg font-bold text-white",
                        "data-fg-bjgw30": "2.98:2.17440:/src/app/components/Settings.tsx:83:13:3602:60:e:p:t",
                        children: "Trung Nguyễn"
                    }, void 0, false, {
                        fileName: "/workspaces/default/code/src/app/components/Settings.tsx",
                        lineNumber: 103,
                        columnNumber: 13
                    }, this), /* @__PURE__ */
                    jsxDEV(FGCmp, {
                        _fgT: "p",
                        _fgS: "bjgw32",
                        _fgB: 1780451178304,
                        className: "text-sm text-white/75",
                        "data-fg-bjgw32": "2.98:2.17440:/src/app/components/Settings.tsx:84:13:3675:57:e:p:t",
                        children: "nvtqx1@gmail.com"
                    }, void 0, false, {
                        fileName: "/workspaces/default/code/src/app/components/Settings.tsx",
                        lineNumber: 104,
                        columnNumber: 13
                    }, this), /* @__PURE__ */
                    jsxDEV(FGCmp, {
                        _fgT: "span",
                        _fgS: "bjgw34",
                        _fgB: 1780451178304,
                        className: "inline-block mt-1 px-3 py-0.5 bg-white/20 border border-white/30 rounded-full text-xs text-white",
                        "data-fg-bjgw34": "2.98:2.17440:/src/app/components/Settings.tsx:85:13:3745:160:e:span:t",
                        children: "Thành viên"
                    }, void 0, false, {
                        fileName: "/workspaces/default/code/src/app/components/Settings.tsx",
                        lineNumber: 105,
                        columnNumber: 13
                    }, this)]
                }, void 0, true, {
                    fileName: "/workspaces/default/code/src/app/components/Settings.tsx",
                    lineNumber: 102,
                    columnNumber: 11
                }, this)]
            }, void 0, true, {
                fileName: "/workspaces/default/code/src/app/components/Settings.tsx",
                lineNumber: 98,
                columnNumber: 9
            }, this)]
        }, void 0, true, {
            fileName: "/workspaces/default/code/src/app/components/Settings.tsx",
            lineNumber: 88,
            columnNumber: 7
        }, this), /* @__PURE__ */
        jsxDEV(FGCmp, {
            _fgT: "div",
            _fgS: "bjgw36",
            _fgB: 1780451178304,
            className: "px-4 -mt-8 space-y-3 pb-6",
            "data-fg-bjgw36": "2.98:2.17440:/src/app/components/Settings.tsx:92:7:3958:3292:e:div:xtetxtetxtetxte",
            children: [/* @__PURE__ */
            jsxDEV(FGCmp, {
                _fgT: "div",
                _fgS: "bjgw38",
                _fgB: 1780451178304,
                className: "bg-card rounded-2xl shadow-sm border border-outline-variant/20 overflow-hidden",
                "data-fg-bjgw38": "2.98:2.17440:/src/app/components/Settings.tsx:94:9:4034:529:e:div:etetete",
                children: [/* @__PURE__ */
                jsxDEV(FGCmp, {
                    _fgT: "p",
                    _fgS: "bjgw39",
                    _fgB: 1780451178304,
                    className: "text-xs font-semibold text-on-surface-variant px-4 pt-4 pb-2 uppercase tracking-wide",
                    "data-fg-bjgw39": "2.98:2.17440:/src/app/components/Settings.tsx:95:11:4141:109:e:p:t",
                    children: "Hồ sơ"
                }, void 0, false, {
                    fileName: "/workspaces/default/code/src/app/components/Settings.tsx",
                    lineNumber: 115,
                    columnNumber: 11
                }, this), /* @__PURE__ */
                jsxDEV(FGCmp, {
                    _fgT: MenuItem,
                    _fgS: "bjgw41",
                    _fgB: 1780451178304,
                    icon: User,
                    label: "Chỉnh sửa hồ sơ",
                    iconBg: "#EDE9FD",
                    iconColor: "#8B7FE8",
                    onClick: () => navigate("/edit-profile"),
                    "data-fg-bjgw41": "2.98:2.17440:/src/app/components/Settings.tsx:96:11:4261:127:e:MenuItem::::::BzXi"
                }, void 0, false, {
                    fileName: "/workspaces/default/code/src/app/components/Settings.tsx",
                    lineNumber: 116,
                    columnNumber: 11
                }, this), /* @__PURE__ */
                jsxDEV(FGCmp, {
                    _fgT: Divider,
                    _fgS: "bjgw42",
                    _fgB: 1780451178304,
                    "data-fg-bjgw42": "2.98:2.17440:/src/app/components/Settings.tsx:97:11:4399:11:e:Divider::::::DMkj"
                }, void 0, false, {
                    fileName: "/workspaces/default/code/src/app/components/Settings.tsx",
                    lineNumber: 117,
                    columnNumber: 11
                }, this), /* @__PURE__ */
                jsxDEV(FGCmp, {
                    _fgT: MenuItem,
                    _fgS: "bjgw43",
                    _fgB: 1780451178304,
                    icon: Lock,
                    label: "Đổi mật khẩu",
                    iconBg: "#EDE9FD",
                    iconColor: "#8B7FE8",
                    onClick: () => navigate("/change-password"),
                    "data-fg-bjgw43": "2.98:2.17440:/src/app/components/Settings.tsx:98:11:4421:127:e:MenuItem::::::BzXi"
                }, void 0, false, {
                    fileName: "/workspaces/default/code/src/app/components/Settings.tsx",
                    lineNumber: 118,
                    columnNumber: 11
                }, this)]
            }, void 0, true, {
                fileName: "/workspaces/default/code/src/app/components/Settings.tsx",
                lineNumber: 114,
                columnNumber: 9
            }, this), /* @__PURE__ */
            jsxDEV(FGCmp, {
                _fgT: "div",
                _fgS: "bjgw45",
                _fgB: 1780451178304,
                className: "bg-card rounded-2xl shadow-sm border border-outline-variant/20 overflow-hidden",
                "data-fg-bjgw45": "2.98:2.17440:/src/app/components/Settings.tsx:102:9:4599:1700:e:div:etetetetetetete",
                children: [/* @__PURE__ */
                jsxDEV(FGCmp, {
                    _fgT: "p",
                    _fgS: "bjgw46",
                    _fgB: 1780451178304,
                    className: "text-xs font-semibold text-on-surface-variant px-4 pt-4 pb-2 uppercase tracking-wide",
                    "data-fg-bjgw46": "2.98:2.17440:/src/app/components/Settings.tsx:103:11:4706:113:e:p:t",
                    children: "Giao diện"
                }, void 0, false, {
                    fileName: "/workspaces/default/code/src/app/components/Settings.tsx",
                    lineNumber: 123,
                    columnNumber: 11
                }, this), /* @__PURE__ */
                jsxDEV(FGCmp, {
                    _fgT: MenuItem,
                    _fgS: "bjgw48",
                    _fgB: 1780451178304,
                    icon: Moon,
                    label: "Giao diện",
                    sub: themeLabel,
                    iconBg: "#D0F5F3",
                    iconColor: "#4ECDC4",
                    onClick: () => setPopup("theme"),
                    "data-fg-bjgw48": "2.98:2.17440:/src/app/components/Settings.tsx:104:11:4830:130:e:MenuItem::::::BzXi"
                }, void 0, false, {
                    fileName: "/workspaces/default/code/src/app/components/Settings.tsx",
                    lineNumber: 124,
                    columnNumber: 11
                }, this), /* @__PURE__ */
                jsxDEV(FGCmp, {
                    _fgT: Divider,
                    _fgS: "bjgw49",
                    _fgB: 1780451178304,
                    "data-fg-bjgw49": "2.98:2.17440:/src/app/components/Settings.tsx:105:11:4971:11:e:Divider::::::DMkj"
                }, void 0, false, {
                    fileName: "/workspaces/default/code/src/app/components/Settings.tsx",
                    lineNumber: 125,
                    columnNumber: 11
                }, this), /* @__PURE__ */
                jsxDEV(FGCmp, {
                    _fgT: "div",
                    _fgS: "bjgw50",
                    _fgB: 1780451178304,
                    className: "flex items-center justify-between px-4 py-3.5",
                    "data-fg-bjgw50": "2.98:2.17440:/src/app/components/Settings.tsx:106:11:4993:958:e:div:ete",
                    children: [/* @__PURE__ */
                    jsxDEV(FGCmp, {
                        _fgT: "div",
                        _fgS: "bjgw51",
                        _fgB: 1780451178304,
                        className: "flex items-center gap-3",
                        "data-fg-bjgw51": "2.98:2.17440:/src/app/components/Settings.tsx:107:13:5069:360:e:div:ete",
                        children: [/* @__PURE__ */
                        jsxDEV(FGCmp, {
                            _fgT: "div",
                            _fgS: "bjgw52",
                            _fgB: 1780451178304,
                            className: "w-9 h-9 rounded-full flex items-center justify-center",
                            style: {
                                background: "#FFF8E1"
                            },
                            "data-fg-bjgw52": "2.98:2.17440:/src/app/components/Settings.tsx:108:15:5125:212:e:div:e",
                            children: /* @__PURE__ */
                            jsxDEV(FGCmp, {
                                _fgT: Bell,
                                _fgS: "bjgw53",
                                _fgB: 1780451178304,
                                className: "w-4.5 h-4.5 w-5 h-5",
                                style: {
                                    color: "#FF8F00"
                                },
                                "data-fg-bjgw53": "2.98:2.17440:/src/app/components/Settings.tsx:109:17:5247:69:e:Bell::::::CiHR"
                            }, void 0, false, {
                                fileName: "/workspaces/default/code/src/app/components/Settings.tsx",
                                lineNumber: 129,
                                columnNumber: 17
                            }, this)
                        }, void 0, false, {
                            fileName: "/workspaces/default/code/src/app/components/Settings.tsx",
                            lineNumber: 128,
                            columnNumber: 15
                        }, this), /* @__PURE__ */
                        jsxDEV(FGCmp, {
                            _fgT: "span",
                            _fgS: "bjgw54",
                            _fgB: 1780451178304,
                            className: "text-sm text-on-surface",
                            "data-fg-bjgw54": "2.98:2.17440:/src/app/components/Settings.tsx:111:15:5352:58:e:span:t",
                            children: "Thông báo"
                        }, void 0, false, {
                            fileName: "/workspaces/default/code/src/app/components/Settings.tsx",
                            lineNumber: 131,
                            columnNumber: 15
                        }, this)]
                    }, void 0, true, {
                        fileName: "/workspaces/default/code/src/app/components/Settings.tsx",
                        lineNumber: 127,
                        columnNumber: 13
                    }, this), /* @__PURE__ */
                    jsxDEV(FGCmp, {
                        _fgT: "button",
                        _fgS: "bjgw56",
                        _fgB: 1780451178304,
                        onClick: () => setNotifOn(!notifOn),
                        className: "relative w-12 h-6 rounded-full transition-colors",
                        style: {
                            background: notifOn ? "#8B7FE8" : "var(--md-sys-color-surface-variant)"
                        },
                        "data-fg-bjgw56": "2.98:2.17440:/src/app/components/Settings.tsx:113:13:5442:492:e:button:e",
                        children: /* @__PURE__ */
                        jsxDEV(FGCmp, {
                            _fgT: "div",
                            _fgS: "bjgw57",
                            _fgB: 1780451178304,
                            className: "absolute top-1 w-4 h-4 rounded-full bg-white shadow transition-transform",
                            style: {
                                transform: notifOn ? "translateX(28px)" : "translateX(4px)"
                            },
                            "data-fg-bjgw57": "2.98:2.17440:/src/app/components/Settings.tsx:118:15:5702:210:e:div"
                        }, void 0, false, {
                            fileName: "/workspaces/default/code/src/app/components/Settings.tsx",
                            lineNumber: 138,
                            columnNumber: 15
                        }, this)
                    }, void 0, false, {
                        fileName: "/workspaces/default/code/src/app/components/Settings.tsx",
                        lineNumber: 133,
                        columnNumber: 13
                    }, this)]
                }, void 0, true, {
                    fileName: "/workspaces/default/code/src/app/components/Settings.tsx",
                    lineNumber: 126,
                    columnNumber: 11
                }, this), /* @__PURE__ */
                jsxDEV(FGCmp, {
                    _fgT: Divider,
                    _fgS: "bjgw58",
                    _fgB: 1780451178304,
                    "data-fg-bjgw58": "2.98:2.17440:/src/app/components/Settings.tsx:124:11:5962:11:e:Divider::::::DMkj"
                }, void 0, false, {
                    fileName: "/workspaces/default/code/src/app/components/Settings.tsx",
                    lineNumber: 144,
                    columnNumber: 11
                }, this), /* @__PURE__ */
                jsxDEV(FGCmp, {
                    _fgT: MenuItem,
                    _fgS: "bjgw59",
                    _fgB: 1780451178304,
                    icon: Globe,
                    label: "Ngôn ngữ",
                    sub: langLabel,
                    iconBg: "#D0F5F3",
                    iconColor: "#4ECDC4",
                    onClick: () => setPopup("language"),
                    "data-fg-bjgw59": "2.98:2.17440:/src/app/components/Settings.tsx:125:11:5984:132:e:MenuItem::::::BzXi"
                }, void 0, false, {
                    fileName: "/workspaces/default/code/src/app/components/Settings.tsx",
                    lineNumber: 145,
                    columnNumber: 11
                }, this), /* @__PURE__ */
                jsxDEV(FGCmp, {
                    _fgT: Divider,
                    _fgS: "bjgw60",
                    _fgB: 1780451178304,
                    "data-fg-bjgw60": "2.98:2.17440:/src/app/components/Settings.tsx:126:11:6127:11:e:Divider::::::DMkj"
                }, void 0, false, {
                    fileName: "/workspaces/default/code/src/app/components/Settings.tsx",
                    lineNumber: 146,
                    columnNumber: 11
                }, this), /* @__PURE__ */
                jsxDEV(FGCmp, {
                    _fgT: MenuItem,
                    _fgS: "bjgw61",
                    _fgB: 1780451178304,
                    icon: DollarSign,
                    label: "Tiền tệ",
                    sub: currency,
                    iconBg: "#E8F5E9",
                    iconColor: "#2E7D32",
                    onClick: () => setPopup("currency"),
                    "data-fg-bjgw61": "2.98:2.17440:/src/app/components/Settings.tsx:127:11:6149:135:e:MenuItem::::::BzXi"
                }, void 0, false, {
                    fileName: "/workspaces/default/code/src/app/components/Settings.tsx",
                    lineNumber: 147,
                    columnNumber: 11
                }, this)]
            }, void 0, true, {
                fileName: "/workspaces/default/code/src/app/components/Settings.tsx",
                lineNumber: 122,
                columnNumber: 9
            }, this), /* @__PURE__ */
            jsxDEV(FGCmp, {
                _fgT: "div",
                _fgS: "bjgw63",
                _fgB: 1780451178304,
                className: "bg-card rounded-2xl shadow-sm border border-outline-variant/20 overflow-hidden",
                "data-fg-bjgw63": "2.98:2.17440:/src/app/components/Settings.tsx:131:9:6333:541:e:div:etetete",
                children: [/* @__PURE__ */
                jsxDEV(FGCmp, {
                    _fgT: "p",
                    _fgS: "bjgw64",
                    _fgB: 1780451178304,
                    className: "text-xs font-semibold text-on-surface-variant px-4 pt-4 pb-2 uppercase tracking-wide",
                    "data-fg-bjgw64": "2.98:2.17440:/src/app/components/Settings.tsx:132:11:6440:113:e:p:t",
                    children: "Phiên bản"
                }, void 0, false, {
                    fileName: "/workspaces/default/code/src/app/components/Settings.tsx",
                    lineNumber: 152,
                    columnNumber: 11
                }, this), /* @__PURE__ */
                jsxDEV(FGCmp, {
                    _fgT: MenuItem,
                    _fgS: "bjgw66",
                    _fgB: 1780451178304,
                    icon: Info,
                    label: "Thông tin ứng dụng",
                    sub: "1.0.0",
                    iconBg: "#EDE9FD",
                    iconColor: "#8B7FE8",
                    onClick: () => setPopup("appinfo"),
                    "data-fg-bjgw66": "2.98:2.17440:/src/app/components/Settings.tsx:133:11:6564:136:e:MenuItem::::::BzXi"
                }, void 0, false, {
                    fileName: "/workspaces/default/code/src/app/components/Settings.tsx",
                    lineNumber: 153,
                    columnNumber: 11
                }, this), /* @__PURE__ */
                jsxDEV(FGCmp, {
                    _fgT: Divider,
                    _fgS: "bjgw67",
                    _fgB: 1780451178304,
                    "data-fg-bjgw67": "2.98:2.17440:/src/app/components/Settings.tsx:134:11:6711:11:e:Divider::::::DMkj"
                }, void 0, false, {
                    fileName: "/workspaces/default/code/src/app/components/Settings.tsx",
                    lineNumber: 154,
                    columnNumber: 11
                }, this), /* @__PURE__ */
                jsxDEV(FGCmp, {
                    _fgT: MenuItem,
                    _fgS: "bjgw68",
                    _fgB: 1780451178304,
                    icon: Shield,
                    label: "Chính sách bảo mật",
                    iconBg: "#EDE9FD",
                    iconColor: "#8B7FE8",
                    onClick: () => setPopup("privacy"),
                    "data-fg-bjgw68": "2.98:2.17440:/src/app/components/Settings.tsx:135:11:6733:126:e:MenuItem::::::BzXi"
                }, void 0, false, {
                    fileName: "/workspaces/default/code/src/app/components/Settings.tsx",
                    lineNumber: 155,
                    columnNumber: 11
                }, this)]
            }, void 0, true, {
                fileName: "/workspaces/default/code/src/app/components/Settings.tsx",
                lineNumber: 151,
                columnNumber: 9
            }, this), /* @__PURE__ */
            jsxDEV(FGCmp, {
                _fgT: "button",
                _fgS: "bjgw70",
                _fgB: 1780451178304,
                onClick: onLogout,
                className: "w-full py-4 rounded-2xl font-semibold flex items-center justify-center gap-2 border-2 hover:bg-red-50 transition-colors",
                style: {
                    borderColor: "#ef4444",
                    color: "#ef4444"
                },
                "data-fg-bjgw70": "2.98:2.17440:/src/app/components/Settings.tsx:139:9:6907:330:e:button:et",
                children: [/* @__PURE__ */
                jsxDEV(FGCmp, {
                    _fgT: LogOut,
                    _fgS: "bjgw71",
                    _fgB: 1780451178304,
                    className: "w-5 h-5",
                    "data-fg-bjgw71": "2.98:2.17440:/src/app/components/Settings.tsx:144:11:7169:30:e:LogOut::::::B3pg"
                }, void 0, false, {
                    fileName: "/workspaces/default/code/src/app/components/Settings.tsx",
                    lineNumber: 164,
                    columnNumber: 11
                }, this), "Đăng xuất"]
            }, void 0, true, {
                fileName: "/workspaces/default/code/src/app/components/Settings.tsx",
                lineNumber: 159,
                columnNumber: 9
            }, this)]
        }, void 0, true, {
            fileName: "/workspaces/default/code/src/app/components/Settings.tsx",
            lineNumber: 112,
            columnNumber: 7
        }, this), popup === "theme" && /* @__PURE__ */
        jsxDEV(FGCmp, {
            _fgT: PopupModal,
            _fgS: "bjgw75",
            _fgB: 1780451178304,
            title: "Chọn giao diện",
            onClose: () => setPopup(null),
            "data-fg-bjgw75": "2.98:2.17440:/src/app/components/Settings.tsx:151:9:7311:402:e:PopupModal:etete:::::DEMn",
            children: [/* @__PURE__ */
            jsxDEV(FGCmp, {
                _fgT: RadioOption,
                _fgS: "bjgw76",
                _fgB: 1780451178304,
                label: "Theo hệ thống",
                checked: theme === "system",
                onSelect: () => setTheme("system"),
                "data-fg-bjgw76": "2.98:2.17440:/src/app/components/Settings.tsx:152:11:7388:102:e:RadioOption::::::DBua"
            }, void 0, false, {
                fileName: "/workspaces/default/code/src/app/components/Settings.tsx",
                lineNumber: 172,
                columnNumber: 11
            }, this), /* @__PURE__ */
            jsxDEV(FGCmp, {
                _fgT: RadioOption,
                _fgS: "bjgw77",
                _fgB: 1780451178304,
                label: "Sáng",
                checked: theme === "light",
                onSelect: () => setTheme("light"),
                "data-fg-bjgw77": "2.98:2.17440:/src/app/components/Settings.tsx:153:11:7501:91:e:RadioOption::::::DBua"
            }, void 0, false, {
                fileName: "/workspaces/default/code/src/app/components/Settings.tsx",
                lineNumber: 173,
                columnNumber: 11
            }, this), /* @__PURE__ */
            jsxDEV(FGCmp, {
                _fgT: RadioOption,
                _fgS: "bjgw78",
                _fgB: 1780451178304,
                label: "Tối",
                checked: theme === "dark",
                onSelect: () => setTheme("dark"),
                "data-fg-bjgw78": "2.98:2.17440:/src/app/components/Settings.tsx:154:11:7603:88:e:RadioOption::::::DBua"
            }, void 0, false, {
                fileName: "/workspaces/default/code/src/app/components/Settings.tsx",
                lineNumber: 174,
                columnNumber: 11
            }, this)]
        }, void 0, true, {
            fileName: "/workspaces/default/code/src/app/components/Settings.tsx",
            lineNumber: 171,
            columnNumber: 7
        }, this), popup === "language" && /* @__PURE__ */
        jsxDEV(FGCmp, {
            _fgT: PopupModal,
            _fgS: "bjgw80",
            _fgB: 1780451178304,
            title: "Chọn ngôn ngữ",
            onClose: () => setPopup(null),
            "data-fg-bjgw80": "2.98:2.17440:/src/app/components/Settings.tsx:158:9:7764:284:e:PopupModal:ete:::::DEMn",
            children: [/* @__PURE__ */
            jsxDEV(FGCmp, {
                _fgT: RadioOption,
                _fgS: "bjgw81",
                _fgB: 1780451178304,
                label: "Tiếng Việt",
                checked: lang === "vi",
                onSelect: () => setLang("vi"),
                "data-fg-bjgw81": "2.98:2.17440:/src/app/components/Settings.tsx:159:11:7840:89:e:RadioOption::::::DBua"
            }, void 0, false, {
                fileName: "/workspaces/default/code/src/app/components/Settings.tsx",
                lineNumber: 179,
                columnNumber: 11
            }, this), /* @__PURE__ */
            jsxDEV(FGCmp, {
                _fgT: RadioOption,
                _fgS: "bjgw82",
                _fgB: 1780451178304,
                label: "English",
                checked: lang === "en",
                onSelect: () => setLang("en"),
                "data-fg-bjgw82": "2.98:2.17440:/src/app/components/Settings.tsx:160:11:7940:86:e:RadioOption::::::DBua"
            }, void 0, false, {
                fileName: "/workspaces/default/code/src/app/components/Settings.tsx",
                lineNumber: 180,
                columnNumber: 11
            }, this)]
        }, void 0, true, {
            fileName: "/workspaces/default/code/src/app/components/Settings.tsx",
            lineNumber: 178,
            columnNumber: 7
        }, this), popup === "currency" && /* @__PURE__ */
        jsxDEV(FGCmp, {
            _fgT: PopupModal,
            _fgS: "bjgw84",
            _fgB: 1780451178304,
            title: "Chọn tiền tệ",
            onClose: () => setPopup(null),
            "data-fg-bjgw84": "2.98:2.17440:/src/app/components/Settings.tsx:164:9:8099:407:e:PopupModal:etete:::::DEMn",
            children: [/* @__PURE__ */
            jsxDEV(FGCmp, {
                _fgT: RadioOption,
                _fgS: "bjgw85",
                _fgB: 1780451178304,
                label: "VND (₫)",
                checked: currency === "VND",
                onSelect: () => setCurrency("VND"),
                "data-fg-bjgw85": "2.98:2.17440:/src/app/components/Settings.tsx:165:11:8174:96:e:RadioOption::::::DBua"
            }, void 0, false, {
                fileName: "/workspaces/default/code/src/app/components/Settings.tsx",
                lineNumber: 185,
                columnNumber: 11
            }, this), /* @__PURE__ */
            jsxDEV(FGCmp, {
                _fgT: RadioOption,
                _fgS: "bjgw86",
                _fgB: 1780451178304,
                label: "USD ($)",
                checked: currency === "USD",
                onSelect: () => setCurrency("USD"),
                "data-fg-bjgw86": "2.98:2.17440:/src/app/components/Settings.tsx:166:11:8281:96:e:RadioOption::::::DBua"
            }, void 0, false, {
                fileName: "/workspaces/default/code/src/app/components/Settings.tsx",
                lineNumber: 186,
                columnNumber: 11
            }, this), /* @__PURE__ */
            jsxDEV(FGCmp, {
                _fgT: RadioOption,
                _fgS: "bjgw87",
                _fgB: 1780451178304,
                label: "EUR (€)",
                checked: currency === "EUR",
                onSelect: () => setCurrency("EUR"),
                "data-fg-bjgw87": "2.98:2.17440:/src/app/components/Settings.tsx:167:11:8388:96:e:RadioOption::::::DBua"
            }, void 0, false, {
                fileName: "/workspaces/default/code/src/app/components/Settings.tsx",
                lineNumber: 187,
                columnNumber: 11
            }, this)]
        }, void 0, true, {
            fileName: "/workspaces/default/code/src/app/components/Settings.tsx",
            lineNumber: 184,
            columnNumber: 7
        }, this), popup === "appinfo" && /* @__PURE__ */
        jsxDEV(FGCmp, {
            _fgT: PopupModal,
            _fgS: "bjgw89",
            _fgB: 1780451178304,
            title: "Thông tin ứng dụng",
            onClose: () => setPopup(null),
            "data-fg-bjgw89": "2.98:2.17440:/src/app/components/Settings.tsx:171:9:8556:659:e:PopupModal:x:::::DEMn",
            children: [{
                label: "Tên",
                value: "Chi Tiêu Thông Minh"
            }, {
                label: "Phiên bản",
                value: "1.0.0"
            }, {
                label: "Phát triển bởi",
                value: "Dev Team"
            }, {
                label: "Cập nhật",
                value: "05/2026"
            }].map( (r) => /* @__PURE__ */
            jsxDEV(FGCmp, {
                _fgT: "div",
                _fgS: "bjgw91",
                _fgB: 1780451178304,
                className: "flex justify-between py-2 border-b border-outline-variant/30",
                "data-fg-bjgw91": "2.98:2.17440:/src/app/components/Settings.tsx:178:13:8902:277:e:div:ete",
                children: [/* @__PURE__ */
                jsxDEV(FGCmp, {
                    _fgT: "span",
                    _fgS: "bjgw92",
                    _fgB: 1780451178304,
                    className: "text-sm text-on-surface-variant",
                    "data-fg-bjgw92": "2.98:2.17440:/src/app/components/Settings.tsx:179:15:9009:66:e:span:x",
                    children: r.label
                }, void 0, false, {
                    fileName: "/workspaces/default/code/src/app/components/Settings.tsx",
                    lineNumber: 199,
                    columnNumber: 15
                }, this), /* @__PURE__ */
                jsxDEV(FGCmp, {
                    _fgT: "span",
                    _fgS: "bjgw94",
                    _fgB: 1780451178304,
                    className: "text-sm font-medium text-on-surface",
                    "data-fg-bjgw94": "2.98:2.17440:/src/app/components/Settings.tsx:180:15:9090:70:e:span:x",
                    children: r.value
                }, void 0, false, {
                    fileName: "/workspaces/default/code/src/app/components/Settings.tsx",
                    lineNumber: 200,
                    columnNumber: 15
                }, this)]
            }, r.label, true, {
                fileName: "/workspaces/default/code/src/app/components/Settings.tsx",
                lineNumber: 198,
                columnNumber: 9
            }, this))
        }, void 0, false, {
            fileName: "/workspaces/default/code/src/app/components/Settings.tsx",
            lineNumber: 191,
            columnNumber: 7
        }, this), popup === "privacy" && /* @__PURE__ */
        jsxDEV(FGCmp, {
            _fgT: PopupModal,
            _fgS: "bjgw97",
            _fgB: 1780451178304,
            title: "Chính sách bảo mật",
            onClose: () => setPopup(null),
            "data-fg-bjgw97": "2.98:2.17440:/src/app/components/Settings.tsx:186:9:9265:982:e:PopupModal:xte:::::DEMn",
            children: [[{
                icon: Shield,
                text: "Dữ liệu của bạn được bảo vệ và an toàn"
            }, {
                icon: Lock,
                text: "Chúng tôi không chia sẻ thông tin cá nhân với bên thứ ba"
            }, {
                icon: User,
                text: "Bạn có toàn quyền truy cập, sửa đổi và xóa dữ liệu của mình"
            }].map( (r, i) => {
                const Icon = r.icon;
                return /* @__PURE__ */
                jsxDEV(FGCmp, {
                    _fgT: "div",
                    _fgS: "bjgw99",
                    _fgB: 1780451178304,
                    className: "flex items-start gap-3 py-2",
                    "data-fg-bjgw99": "2.98:2.17440:/src/app/components/Settings.tsx:194:15:9714:384:e:div:ete",
                    children: [/* @__PURE__ */
                    jsxDEV(FGCmp, {
                        _fgT: "div",
                        _fgS: "bjgw100",
                        _fgB: 1780451178304,
                        className: "w-7 h-7 rounded-full flex items-center justify-center flex-shrink-0 mt-0.5",
                        style: {
                            background: "#EDE9FD"
                        },
                        "data-fg-bjgw100": "2.98:2.17440:/src/app/components/Settings.tsx:195:17:9784:225:e:div:e",
                        children: /* @__PURE__ */
                        jsxDEV(FGCmp, {
                            _fgT: Icon,
                            _fgS: "bjgw101",
                            _fgB: 1780451178304,
                            className: "w-4 h-4",
                            style: {
                                color: "#8B7FE8"
                            },
                            "data-fg-bjgw101": "2.98:2.17440:/src/app/components/Settings.tsx:196:19:9929:57:e:Icon"
                        }, void 0, false, {
                            fileName: "/workspaces/default/code/src/app/components/Settings.tsx",
                            lineNumber: 216,
                            columnNumber: 19
                        }, this)
                    }, void 0, false, {
                        fileName: "/workspaces/default/code/src/app/components/Settings.tsx",
                        lineNumber: 215,
                        columnNumber: 17
                    }, this), /* @__PURE__ */
                    jsxDEV(FGCmp, {
                        _fgT: "p",
                        _fgS: "bjgw102",
                        _fgB: 1780451178304,
                        className: "text-sm text-on-surface",
                        "data-fg-bjgw102": "2.98:2.17440:/src/app/components/Settings.tsx:198:17:10026:51:e:p:x",
                        children: r.text
                    }, void 0, false, {
                        fileName: "/workspaces/default/code/src/app/components/Settings.tsx",
                        lineNumber: 218,
                        columnNumber: 17
                    }, this)]
                }, i, true, {
                    fileName: "/workspaces/default/code/src/app/components/Settings.tsx",
                    lineNumber: 214,
                    columnNumber: 13
                }, this);
            }
            ), /* @__PURE__ */
            jsxDEV(FGCmp, {
                _fgT: "p",
                _fgS: "bjgw104",
                _fgB: 1780451178304,
                className: "text-xs text-on-surface-variant mt-2",
                "data-fg-bjgw104": "2.98:2.17440:/src/app/components/Settings.tsx:202:11:10138:87:e:p:t",
                children: "Liên hệ: support@spendingapp.vn"
            }, void 0, false, {
                fileName: "/workspaces/default/code/src/app/components/Settings.tsx",
                lineNumber: 222,
                columnNumber: 11
            }, this)]
        }, void 0, true, {
            fileName: "/workspaces/default/code/src/app/components/Settings.tsx",
            lineNumber: 206,
            columnNumber: 7
        }, this)]
    }, void 0, true, {
        fileName: "/workspaces/default/code/src/app/components/Settings.tsx",
        lineNumber: 86,
        columnNumber: 5
    }, this);
}
_s(Settings, "g4YlKYj6mwLsFIxe4C8zmhKya3Y=", false, function() {
    return [useNavigate];
});
_c3 = Settings;
function MenuItem({icon: Icon, label, sub, iconBg, iconColor, onClick}) {
    return /* @__PURE__ */
    jsxDEV(FGCmp, {
        _fgT: "button",
        _fgS: "bjgw106",
        _fgB: 1780451178304,
        _fgD: true,
        onClick,
        className: "w-full flex items-center justify-between px-4 py-3.5 hover:bg-surface-variant/40 transition-colors",
        "data-fg-bjgw106": "2.98:2.17440:/src/app/components/Settings.tsx:216:5:10489:675:e:button:ete:1",
        children: [/* @__PURE__ */
        jsxDEV(FGCmp, {
            _fgT: "div",
            _fgS: "bjgw107",
            _fgB: 1780451178304,
            className: "flex items-center gap-3",
            "data-fg-bjgw107": "2.98:2.17440:/src/app/components/Settings.tsx:217:7:10633:450:e:div:ete",
            children: [/* @__PURE__ */
            jsxDEV(FGCmp, {
                _fgT: "div",
                _fgS: "bjgw108",
                _fgB: 1780451178304,
                className: "w-9 h-9 rounded-full flex items-center justify-center flex-shrink-0",
                style: {
                    background: iconBg
                },
                "data-fg-bjgw108": "2.98:2.17440:/src/app/components/Settings.tsx:218:9:10683:199:e:div:e",
                children: /* @__PURE__ */
                jsxDEV(FGCmp, {
                    _fgT: Icon,
                    _fgS: "bjgw109",
                    _fgB: 1780451178304,
                    className: "w-5 h-5",
                    style: {
                        color: iconColor
                    },
                    "data-fg-bjgw109": "2.98:2.17440:/src/app/components/Settings.tsx:219:11:10810:57:e:Icon"
                }, void 0, false, {
                    fileName: "/workspaces/default/code/src/app/components/Settings.tsx",
                    lineNumber: 239,
                    columnNumber: 11
                }, this)
            }, void 0, false, {
                fileName: "/workspaces/default/code/src/app/components/Settings.tsx",
                lineNumber: 238,
                columnNumber: 9
            }, this), /* @__PURE__ */
            jsxDEV(FGCmp, {
                _fgT: "div",
                _fgS: "bjgw110",
                _fgB: 1780451178304,
                className: "text-left",
                "data-fg-bjgw110": "2.98:2.17440:/src/app/components/Settings.tsx:221:9:10891:179:e:div:etx",
                children: [/* @__PURE__ */
                jsxDEV(FGCmp, {
                    _fgT: "p",
                    _fgS: "bjgw111",
                    _fgB: 1780451178304,
                    className: "text-sm text-on-surface",
                    "data-fg-bjgw111": "2.98:2.17440:/src/app/components/Settings.tsx:222:11:10929:50:e:p:x",
                    children: label
                }, void 0, false, {
                    fileName: "/workspaces/default/code/src/app/components/Settings.tsx",
                    lineNumber: 242,
                    columnNumber: 11
                }, this), sub && /* @__PURE__ */
                jsxDEV(FGCmp, {
                    _fgT: "p",
                    _fgS: "bjgw114",
                    _fgB: 1780451178304,
                    className: "text-xs text-on-surface-variant",
                    "data-fg-bjgw114": "2.98:2.17440:/src/app/components/Settings.tsx:223:19:10998:56:e:p:x",
                    children: sub
                }, void 0, false, {
                    fileName: "/workspaces/default/code/src/app/components/Settings.tsx",
                    lineNumber: 243,
                    columnNumber: 19
                }, this)]
            }, void 0, true, {
                fileName: "/workspaces/default/code/src/app/components/Settings.tsx",
                lineNumber: 241,
                columnNumber: 9
            }, this)]
        }, void 0, true, {
            fileName: "/workspaces/default/code/src/app/components/Settings.tsx",
            lineNumber: 237,
            columnNumber: 7
        }, this), /* @__PURE__ */
        jsxDEV(FGCmp, {
            _fgT: ChevronRight,
            _fgS: "bjgw116",
            _fgB: 1780451178304,
            className: "w-4 h-4 text-on-surface-variant",
            "data-fg-bjgw116": "2.98:2.17440:/src/app/components/Settings.tsx:226:7:11090:60:e:ChevronRight::::::ByYJ"
        }, void 0, false, {
            fileName: "/workspaces/default/code/src/app/components/Settings.tsx",
            lineNumber: 246,
            columnNumber: 7
        }, this)]
    }, void 0, true, {
        fileName: "/workspaces/default/code/src/app/components/Settings.tsx",
        lineNumber: 236,
        columnNumber: 5
    }, this);
}
_c4 = MenuItem;
function Divider() {
    return /* @__PURE__ */
    jsxDEV(FGCmp, {
        _fgT: "div",
        _fgS: "bjgw117",
        _fgB: 1780451178304,
        _fgD: true,
        className: "h-px bg-outline-variant/40 mx-4",
        "data-fg-bjgw117": "2.98:2.17440:/src/app/components/Settings.tsx:232:10:11203:51:e:div::1"
    }, void 0, false, {
        fileName: "/workspaces/default/code/src/app/components/Settings.tsx",
        lineNumber: 252,
        columnNumber: 10
    }, this);
}
_c5 = Divider;
var _c, _c2, _c3, _c4, _c5;
$RefreshReg$(_c, "RadioOption");
$RefreshReg$(_c2, "PopupModal");
$RefreshReg$(_c3, "Settings");
$RefreshReg$(_c4, "MenuItem");
$RefreshReg$(_c5, "Divider");
if (import.meta.hot && !inWebWorker) {
    window.$RefreshReg$ = prevRefreshReg;
    window.$RefreshSig$ = prevRefreshSig;
}
if (import.meta.hot && !inWebWorker) {
    RefreshRuntime.__hmr_import(import.meta.url).then( (currentExports) => {
        RefreshRuntime.registerExportsForReactRefresh("/workspaces/default/code/src/app/components/Settings.tsx", currentExports);
        import.meta.hot.accept( (nextExports) => {
            if (!nextExports)
                return;
            const invalidateMessage = RefreshRuntime.validateRefreshBoundaryAndEnqueueUpdate("/workspaces/default/code/src/app/components/Settings.tsx", currentExports, nextExports);
            if (invalidateMessage)
                import.meta.hot.invalidate(invalidateMessage);
        }
        );
    }
    );
}
